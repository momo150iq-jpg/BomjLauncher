package git.artdeell.mojo.tasks;


import static git.artdeell.mojo.Architecture.archAsString;
import static git.artdeell.mojo.MojoApplication.sExecutorService;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.multirt.MultiRTUtils;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class AsyncAssetManager {

    private AsyncAssetManager(){}

    /**
     * Attempt to install bundled Java runtimes (Java 8 & Java 25 for MC 26.3), if necessary
     * @param am App context
     */
    public static void unpackRuntime(AssetManager am) {
        unpackBundledRuntime(am, "components/jre", "Internal", 8);
        unpackBundledRuntime(am, "components/jre-25", "Internal-25", 25);
    }

    private static void unpackBundledRuntime(AssetManager am, String assetDir, String runtimeName, int majorVersion) {
        String rt_version = null;
        String current_rt_version = MultiRTUtils.readInternalRuntimeVersion(runtimeName);
        try {
            rt_version = Tools.read(am.open(assetDir + "/version"));
        } catch (IOException e) {
            Log.i("JREAuto", runtimeName + " was not bundled in this APK.");
            return;
        }
        String exactJREName = MultiRTUtils.getExactJreName(majorVersion);
        if(current_rt_version == null && exactJREName != null && !exactJREName.equals(runtimeName)) return;
        if(rt_version == null) return;
        if(rt_version.equals(current_rt_version)) return;

        String finalRt_version = rt_version;
        sExecutorService.execute(() -> {
            try {
                MultiRTUtils.installRuntimeNamedBinpack(
                        am.open(assetDir + "/universal.tar.xz"),
                        am.open(assetDir + "/bin-" + archAsString(Tools.DEVICE_ARCHITECTURE) + ".tar.xz"),
                        runtimeName, finalRt_version);
                MultiRTUtils.postPrepare(runtimeName);
            } catch (IOException e) {
                Log.e("JREAuto", runtimeName + " unpack failed", e);
            }
        });
    }

    /** Unpack single files, with no regard to version tracking */
    public static void unpackSingleFiles(Context ctx){
        ProgressLayout.setProgress(ProgressLayout.EXTRACT_SINGLE_FILES, 0);
        sExecutorService.execute(() -> {
            try {
                Tools.copyAssetFile(ctx, "default.json", Tools.CTRLMAP_PATH, false);
                Tools.copyAssetFile(ctx, "launcher_profiles.json", Tools.DIR_GAME_NEW, false);
                Tools.copyAssetFile(ctx, "resolv.conf", Tools.DIR_DATA, false);
                Tools.copyAssetFile(ctx, "servers.dat", Tools.DIR_GAME_NEW, false);
                if (Instances.SHARED_DATA_DIRECTORY.exists() || Instances.SHARED_DATA_DIRECTORY.mkdirs()) {
                    Tools.copyAssetFile(ctx, "servers.dat", Instances.SHARED_DATA_DIRECTORY.getAbsolutePath(), false);
                }
            } catch (IOException e) {
                Log.e("AsyncAssetManager", "Failed to unpack critical components !");
            }
            ProgressLayout.clearProgress(ProgressLayout.EXTRACT_SINGLE_FILES);
        });
    }

    public static void unpackComponents(Context ctx){
        ProgressLayout.setProgress(ProgressLayout.EXTRACT_COMPONENTS, 0);
        sExecutorService.execute(() -> {
            tryUnpackComponent(ctx, "caciocavallo", false);
            tryUnpackComponent(ctx, "caciocavallo17", false);

            tryUnpackComponent(ctx, "security", true);
            tryUnpackComponent(ctx, "forge_installer", true);
            tryUnpackComponent(ctx, "authlib-injector", true);
            tryUnpackComponent(ctx, "noblocklist", true);
            ProgressLayout.clearProgress(ProgressLayout.EXTRACT_COMPONENTS);
        });
    }

    private static String readInstalledComponentVersion(File componentRoot) {
        File localVersionFile = new File(componentRoot, "version");
        try(FileInputStream fileInputStream = new FileInputStream(localVersionFile)) {
            return IOUtils.toString(fileInputStream, StandardCharsets.UTF_8);
        }catch (IOException ignored) {}
        return null;
    }

    private static String readBuiltinComponentVersion(AssetManager assetManager, String componentName) {
        String componentVersionLocation = "components/"+componentName+"/version";
        try (InputStream inputStream = assetManager.open(componentVersionLocation)) {
            return IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        }catch (IOException ignored) {}
        return null;
    }

    private static void tryUnpackComponent(Context ctx, String component, boolean privateDirectory) {
        try {
            unpackComponent(ctx, component, privateDirectory);
        }catch (IOException e) {
            Log.e("AssetUnpacker", "Failed to unpack component "+component, e);
        }
    }

    private static void unpackComponent(Context ctx, String component, boolean privateDirectory) throws IOException {
        AssetManager am = ctx.getAssets();
        String rootDir = privateDirectory ? Tools.DIR_DATA : Tools.DIR_GAME_HOME;
        File componentTarget = new File(rootDir, component);
        String installedVersion = readInstalledComponentVersion(componentTarget);
        String builtinVersion = readBuiltinComponentVersion(am, component);
        if(installedVersion != null && installedVersion.equals(builtinVersion)) {
            Log.i("AssetUnpacker", "Component "+component+" is up-to-date, continuing...");
            return;
        }
        Log.i("AssetUnpacker", "Updating "+component);

        if(componentTarget.exists()) {
            FileUtils.deleteDirectory(componentTarget);
        }
        if(!componentTarget.mkdirs()) {
            throw new IOException("Failed to create directory for "+component);
        }

        String componentSource = "components/" + component;

        String[] fileList = am.list(componentSource);
        for (String fileName : fileList) {
            if(fileName.equals("version")) continue;
            String sourcePath = componentSource + "/" + fileName;
            Tools.copyAssetFile(ctx, sourcePath, componentTarget.getAbsolutePath(), true);
        }

        // Always write the version file separately after extracting everything else, to improve
        // reliability.
        Tools.write(new File(componentTarget, "version"), builtinVersion);
    }

    public static void extractDefaultSettings(Context context, File gamedir)  {
        try {
            String gameDirPath = gamedir.getAbsolutePath();
            Tools.copyAssetFile(context, "options.txt", gameDirPath, false);
            Tools.copyAssetFile(context, "servers.dat", gameDirPath, false);
        }catch (IOException e) {
            Tools.showError(context, e);
        }
    }
}
