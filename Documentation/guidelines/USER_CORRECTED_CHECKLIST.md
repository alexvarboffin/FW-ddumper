# User-corrected checklist (verification)

> **Для ИИ-ревьюера:** проверь проект по пунктам ниже. Каждый пункт — реальное требование или замечание пользователя, которое уже должно быть реализовано.
> **Для агента-разработчика:** после каждого требования или замечания пользователя — добавь или обнови пункт здесь **в том же ходе**. Перед правками прочитай весь файл.
> **Для восстановления:** разделы идут в порядке сборки проекта с нуля (P → A → U → D → B → R).

Формат пункта:

    - [ ] ID — что должно быть
      Verify: где смотреть / ожидаемое поведение

Отмечай `[x]` только после проверки в коде/на устройстве.

---

## B. Сборка

- [x] B1 — Android Gradle Plugin в этом проекте — 9.5.0, Kotlin Gradle Plugin — 2.2.10, сборка на JDK 17. Изм. 2026-12-18: было AGP 9.6.0-rc01 → стало 9.5.0, потому что Android Studio поддерживает AGP не новее 9.5.0.
  Verify: корневой `build.gradle.kts` и `gradle/libs.versions.toml` → `agp` / `com.android.application` version `9.5.0`. `org.jetbrains.kotlin.android` version `2.2.10`.
- [x] B5 — Плагин `com.google.gms.google-services` в `app` не применяется: файла `app/google-services.json` нет. Подпись flavor `full` берётся из `keystore.props.file` только если этот файл есть; иначе debug подписывается debug-ключом.
  Verify: в `app/build.gradle.kts` строка `id("com.google.gms.google-services")` закомментирована. `signingConfig` выставляется только при `hasReleaseKeystore`.
- [x] B2 — Скрипты Gradle этого репозитория на Kotlin DSL: `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `lib/build.gradle.kts`, `libsuperuser/build.gradle.kts`. Файлов `*.gradle` в корне, `app`, `lib` и `libsuperuser` нет.
  Verify: эти пять `*.gradle.kts` есть, рядом нет одноимённого `*.gradle`.
- [x] B3 — В скриптах нет classpath `com.jfrog.bintray.gradle:gradle-bintray-plugin` и `com.github.dcendents:android-maven-gradle-plugin`. Эти плагины нигде не применяются, а bintray 1.6 тянет `org.codehaus.groovy.modules.http-builder:http-builder:0.7.2`, которого нет в Google, JCenter, Maven Central и Plugin Portal. Изм. 2026-12-18: `mavenCentral()` и `gradlePluginPortal()` лежат в `pluginManagement.repositories` файла `settings.gradle.kts`, а не в `buildscript`.
  Verify: `gradlew.bat help` не пишет `Could not find com.jfrog.bintray.gradle:gradle-bintray-plugin:1.6` и не пишет `http-builder:0.7.2`.
- [x] B4 — Fabric в модуле `app` закомментирован: classpath `io.fabric.tools:gradle:1.29.0`, `apply(plugin = "io.fabric")` и репозиторий `https://maven.fabric.io/public`. Плагин не резолвится, `maven.fabric.io` отвечает 403.
  Verify: в `app/build.gradle.kts` эти три места в комментариях. `gradlew.bat help` не пишет `Could not find io.fabric.tools:gradle:1.29.0`.
