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

- [x] B1 — Gradle JVM для этого проекта — JDK 1.8. Gradle 6.0.1 поддерживает только Java 1.8–13, JVM 17 и новее для сборки не выбираются.
  Verify: `.idea/gradle.xml` → `gradleJvm` = `1.8`. `C:\Program Files\Java\jdk-1.8\bin\java.exe -version` печатает `1.8.0`.
- [x] B2 — Скрипты Gradle этого репозитория на Kotlin DSL: `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `lib/build.gradle.kts`, `libsuperuser/build.gradle.kts`. Файлов `*.gradle` в корне, `app`, `lib` и `libsuperuser` нет.
  Verify: эти пять `*.gradle.kts` есть, рядом нет одноимённого `*.gradle`.
- [x] B3 — В корневом `build.gradle.kts` нет classpath `com.jfrog.bintray.gradle:gradle-bintray-plugin` и `com.github.dcendents:android-maven-gradle-plugin`. Эти плагины нигде не применяются, а bintray 1.6 тянет `org.codehaus.groovy.modules.http-builder:http-builder:0.7.2`, которого нет в Google, JCenter, Maven Central и Plugin Portal. `buildscript.repositories` содержит `mavenCentral()` и `gradlePluginPortal()`.
  Verify: `gradlew.bat help` не пишет `Could not find com.jfrog.bintray.gradle:gradle-bintray-plugin:1.6` и не пишет `http-builder:0.7.2`.
- [x] B4 — Fabric в модуле `app` закомментирован: classpath `io.fabric.tools:gradle:1.29.0`, `apply(plugin = "io.fabric")` и репозиторий `https://maven.fabric.io/public`. Плагин не резолвится, `maven.fabric.io` отвечает 403.
  Verify: в `app/build.gradle.kts` эти три места в комментариях. `gradlew.bat help` не пишет `Could not find io.fabric.tools:gradle:1.29.0`.
