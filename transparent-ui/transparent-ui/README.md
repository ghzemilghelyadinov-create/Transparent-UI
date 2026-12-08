# Transparent UI (Fabric 1.21.11)

Сборка: открыть папку в IntelliJ IDEA (JDK 21) -> Gradle -> `./gradlew build`.
Если нет gradlew: создай шаблон на https://fabricmc.net/develop/template (1.21.11) и перенеси в него `src/`, `build.gradle`, `gradle.properties`.
Jar лежит в `build/libs/`. Нужны Fabric API, Cloth Config и Mod Menu.

Что подменяется:
- Screen.renderBackground (затемнение/размытие мира) - только внутри мира
- PressableWidget.renderWidget (кнопки: заливка убрана, контур остаётся)
- DrawContext.drawTexture (фон контейнеров: заливка #C6C6C6 и #8B8B8B вырезается, рамки остаются)

Если не заводится, проверь первыми: имя/сигнатуру Screen.renderBackground, конструктор NativeImageBackedTexture, getColorArgb/setColorArgb.
