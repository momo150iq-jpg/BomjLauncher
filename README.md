# BomjLauncher

**BomjLauncher** — мобильный лаунчер *Minecraft: Java Edition* для Android с полной поддержкой **Minecraft 26.3** и **Android 16** (`API 36`).

## Ключевые возможности
- **Minecraft 26.3 & 26.4 Snapshots:** поддержка SDL3 (BlazeSDL), LWJGL 3.4.1 (`shaderc`, `SPIRV-Cross`), Authlib-Injector 1.2.8.
- **Встроенная Java 25 (`Internal-25`) и Java 8:** полный APK уже включает пропатченную под Android 16 среду OpenJDK 25 — запуск 26.3 работает из коробки и с локальным (офлайн) аккаунтом.
- **Android 16 (`targetSdk 36`):** поддержка устройств с 16 KB страницами памяти, исправления `ForegroundService` и `DocumentsProvider`, корректный ландшафтный рендеринг.
- **Современные рендереры:** OpenLTW (OpenGL 3.3 Core поверх GLES 3), Mesa 26.3.0 (Kopper Zink, Freedreno, обновлённый Turnip для Adreno 7xx/8xx).
- **Готов к игре:** профиль `Minecraft 26.3` выбран по умолчанию, сервер `l.bomjpvp.top` предзагружен в мультиплеер.

## Сборка
Сборка выполняется автоматически через GitHub Actions (`.github/workflows/android.yml`). Готовые пакеты `BomjLauncher.apk` (со встроенными JRE 8 и JRE 25) и `BomjLauncher-lite.apk` публикуются во вкладке [Releases](https://github.com/momo150iq-jpg/BomjLauncher/releases).

## Лицензия и благодарности
Распространяется под лицензией **GNU GPLv3** ([LICENSE](LICENSE)). Основано на открытых наработках [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher), [Boardwalk](https://github.com/zhuowei/Boardwalk) и [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher).
