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

- [x] B1 — Сборка идёт на Gradle 8.14.9 и AGP 8.13.0 под JDK 17. Java 25 для этого Gradle не подходит. Изм. 2026-12-18: было JDK 1.8 и Gradle 6.0.1 → стало JDK 17 и Gradle 8.14.9, потому что wrapper уже `gradle-8.14.9`, а AGP 3.4.1 на нём падает с `BuildCompletionListener`.
  Verify: `gradle/wrapper/gradle-wrapper.properties` содержит `gradle-8.14.9`. Корневой `build.gradle.kts` → `com.android.application` version `8.13.0`. `JAVA_HOME` = JDK 17, `gradlew.bat -version` печатает Gradle 8.14.9.
- [x] B5 — Плагин `com.google.gms.google-services` в `app` не применяется: файла `app/google-services.json` нет. Подпись flavor `full` берётся из `keystore.props.file` только если этот файл есть; иначе debug подписывается debug-ключом.
  Verify: в `app/build.gradle.kts` строка `id("com.google.gms.google-services")` закомментирована. `signingConfig` выставляется только при `hasReleaseKeystore`.
- [x] B2 — Скрипты Gradle этого репозитория на Kotlin DSL: `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `lib/build.gradle.kts`, `libsuperuser/build.gradle.kts`. Файлов `*.gradle` в корне, `app`, `lib` и `libsuperuser` нет.
  Verify: эти пять `*.gradle.kts` есть, рядом нет одноимённого `*.gradle`.
- [x] B3 — В скриптах нет classpath `com.jfrog.bintray.gradle:gradle-bintray-plugin` и `com.github.dcendents:android-maven-gradle-plugin`. Эти плагины нигде не применяются, а bintray 1.6 тянет `org.codehaus.groovy.modules.http-builder:http-builder:0.7.2`, которого нет в Google, JCenter, Maven Central и Plugin Portal. Изм. 2026-12-18: `mavenCentral()` и `gradlePluginPortal()` лежат в `pluginManagement.repositories` файла `settings.gradle.kts`, а не в `buildscript`.
  Verify: `gradlew.bat help` не пишет `Could not find com.jfrog.bintray.gradle:gradle-bintray-plugin:1.6` и не пишет `http-builder:0.7.2`.
- [x] B4 — Fabric в модуле `app` закомментирован: classpath `io.fabric.tools:gradle:1.29.0`, `apply(plugin = "io.fabric")` и репозиторий `https://maven.fabric.io/public`. Плагин не резолвится, `maven.fabric.io` отвечает 403.
  Verify: в `app/build.gradle.kts` эти три места в комментариях. `gradlew.bat help` не пишет `Could not find io.fabric.tools:gradle:1.29.0`.
