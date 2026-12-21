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

## D. Данные

- [x] D1 — Вкладка `/dev/` разбирает `ls -la` новой регуляркой. Старая `^(\\w*----|\\w*-\\w)(.*)\\s{1}(\\S*)\\s{1}(\\S*)$` остаётся в комментарии. В список не попадают `total`, `.` и `..`. Ссылка берёт путь после `->`. Каталогом считается только строка с правами на `d`.
  Verify: `Data.LaCommand.parseResult` в `lib/src/main/java/com/walhalla/data/Data.java`. На строке `lrwxrwxrwx ... param -> /dev/block/by-name/param` имя `param`, location `/dev/block/by-name/param`.

## U. UI / UX

- [x] U1 — В строке списка `/dev/` слева от имени есть иконка: папка `ic_kind_folder` для каталога, лист `ic_kind_file` для остальных записей.
  Verify: `item_dev_block_ls.xml` и `item_dev_block.xml` содержат `iv_kind`. `ComplexAdapter` ставит `R.drawable.ic_kind_folder`, когда `isDirectory()`, иначе `R.drawable.ic_kind_file`.
- [x] U2 — Над списком вкладки `/dev/` показан текущий путь навигации и кнопка «Назад». Кнопка и системная «Назад» на этой вкладке возвращают предыдущий каталог. На корневом пути кнопка неактивна.
  Verify: `fragment_blocks_list.xml` — `tv_current_path` и `btn_path_back`. Клик по каталогу меняет текст пути на его location. `BlockListFragment.navigateBack` снимает последний путь.
- [x] U4 — Над списком `/dev/` есть переключатель «Скрыть loop, ram, zram». Включён по умолчанию. Прячет только имена `loop`+цифры, `ram`+цифры и `zram`+цифры. Каталоги, `sd*` и ссылки вроде `boot` остаются.
  Verify: `fragment_blocks_list.xml` → `switch_hide_noise`. `RecyclerFragment.isNoise` не трогает каталог и имя `boot`. Имя `loop12` при включённом переключателе не попадает в список.
- [x] U5 — У устройства в списке `/dev/` под иконкой файла или каталога есть метка размера из `/proc/partitions`. Файл читается напрямую, не через shell. Третья колонка — блоки по 1024 байта, на экране это `96 MB` или `1.5 GB`. У каталога и у имени без размера метка скрыта. Изм. 2026-12-18: было справа от имени и через `Shell.SH` → стало под `iv_kind` и чтение `FileReader` `/proc/partitions`.
  Verify: `PartitionSizes.format(102400)` → `100 MB`. В `item_dev_block_ls.xml` `tv_size` лежит в `kind_column` под `iv_kind`. Каталог `by-name` метку не показывает.
- [x] U6 — Над списком вкладки `/dev/` три строки свойств устройства, без root, через `getprop`: модель и `ro.product.device`; `slot` из `ro.boot.slot_suffix`, `verified` из `ro.boot.verifiedbootstate`, состояние из `ro.boot.vbmeta.device_state`; отпечаток `ro.build.fingerprint` одной строкой. `verified green` зелёный, `yellow`/`orange` оранжевый, `red` красный.
  Verify: `fragment_blocks_list.xml` — `tv_device_title`, `tv_device_boot`, `tv_device_fingerprint`. На SM-S731B первая строка `SM-S731B · r13s`, вторая содержит `slot _a` и `verified green`.
- [x] U7 — Вкладка «Сборка» показывает свойства прошивки без root, командой `getprop`. Пустое значение видно как «—». Есть отпечатки `ro.build.fingerprint`, `ro.system.build.fingerprint`, `ro.vendor.build.fingerprint`, слот, verified boot и `ro.serialno` / `ro.boot.serialno` / `ril.serialnumber`. Значение можно выделить. Изм. 2026-12-21: было сплошным текстом → стало карточками и отдельными строками ключ/значение.
  Verify: третья вкладка, заголовок `action_firmware`. `FirmwareReport.SECTIONS` содержит эти ключи. `fragment_firmware.xml` больше не показывает один `firmware_text`.
- [x] U8 — На вкладке «Сборка» версия Android и SDK стоят в карточке: крупно `Android <release>`, ниже `SDK <sdk>` и патч безопасности. На 25099RP13G это Android 16 и SDK 36.
  Verify: `fragment_firmware.xml` — `firmware_android`, `firmware_sdk`, `firmware_patch`. `FirmwareFragment.bind` берёт `ro.build.version.release` и `ro.build.version.sdk`.
- [x] U9 — На вкладке «Сборка» есть строка сверки отпечатков `ro.build`, `ro.system`, `ro.vendor`, `ro.odm` и `ro.bootimage`. Совпавшие непустые значения дают «Отпечатки совпадают». Разные значения дают «Отпечатки расходятся» и имена ключей.
  Verify: `FirmwareReport.fingerprintStatus`. На 25099RP13G `ro.build.fingerprint` и `ro.vendor.build.fingerprint` различаются, строка должна быть красной и перечислять расхождение.
- [x] U10 — На вкладке «Сборка» есть поиск по полному `getprop` и карточка командной строки ядра. Если `/proc/cmdline` приложению недоступен, в карточке «—».
  Verify: `firmware_search` и `firmware_cmdline`. `FirmwareReport.loadSnapshot` вызывает `getprop` и читает `/proc/cmdline`.
- [x] U11 — Кнопка «Экспорт отчёта» на вкладке «Сборка» сохраняет `firmware-report.txt` в каталог дампов и открывает отправку текста. Ниже список уже снятых образов с размером и датой.
  Verify: `FirmwareFragment.exportReport`, `DumpCatalog.describe`, `firmware_dump_list`.
- [x] U12 — На вкладке `/dev/` кнопка `by-name` открывает первый читаемый каталог из `/dev/block/by-name` и `/dev/block/bootdevice/by-name`. Пункт меню с `bootdevice/by-name` делает то же. Если каталог недоступен, показывается «Каталог by-name недоступен».
  Verify: `btn_by_name`, `ByNamePath.resolve`, `BlockListFragment.openByName`. На SM-S731B `adb shell ls /dev/block/by-name` содержит `boot_a`.
- [x] U13 — У известных имён разделов под именем есть короткая подпись, например `boot_a` — «ядро и ramdisk». Долгое нажатие на строку копирует путь узла.
  Verify: `PartitionHints.of`, `tv_hint`, `ComplexAdapter.copyPath`.
- [x] U14 — Если `ls` каталога разделов отвечает `Permission denied`, над списком красная строка «Нет доступа к этому каталогу».
  Verify: `BlockListFragment.deniedListing`, `tv_list_status`.
- [x] U15 — Перед дампом на карту приложение показывает свободное место. Если известный размер раздела больше свободного места, дамп начинается только после подтверждения. После успешного файла в окне результата есть SHA-256.
  Verify: `MainActivity.dumpSpaceNote`, `MainActivity.hashDump`, `DumpCatalog.sha256`.
- [x] U16 — Ответ `ls` разделов, пришедший когда экран уже сохранил состояние, не роняет приложение.
  Verify: `BlockListFragment.showListing` вызывает `popBackStackImmediate` только если `!isStateSaved()`, и `commitAllowingStateLoss`.
- [x] U17 — На вкладке «Сборка» карточка «Перед прошивкой» показывает слот, verified boot, `flash.locked`, A/B, dynamic partitions, AVB, digest vbmeta, шифрование, платформу, first API, VNDK, Treble и свободное место каталога дампов. Если `getenforce` приложению недоступен, SELinux подписан как «нет доступа».
  Verify: `firmware_preflash`. На SM-S731B карточка содержит `slot _a`, `flash.locked 1`, `platform erd9945`, digest vbmeta.
- [x] U18 — На вкладке «Сборка» карточка «Версии разделов» показывает Android и патч для system, vendor, product, odm, system_ext и bootimage. Если версия раздела отличается от system, строка красная и перечисляет раздел.
  Verify: `firmware_versions`, `FirmwareReport.partitionSummary`, `FirmwareReport.releaseMismatch`. На SM-S731B видно `vendor Android 14` и «Другая версия Android: vendor 14».
- [x] U19 — На вкладке «Сборка» карточка «Смонтированные разделы» читает `/proc/mounts` и показывает точку, ФС, ro/rw и устройство. `apex`, `tmpfs` и overlay в список не входят.
  Verify: `firmware_mounts`, `FirmwareReport.mountLine`. На SM-S731B есть `/vendor erofs ro` и `/data f2fs rw`.
- [x] U20 — На вкладке `/dev/` есть поиск по имени раздела и переключатель «Только текущий слот». При включённом переключателе имена другого слота скрыты, имена без `_a`/`_b` остаются.
  Verify: `block_search`, `switch_current_slot`, `RecyclerFragment.visibleItems`. На SM-S731B поиск `boot_b` показывает `boot_b.img`.
- [ ] U21 — На вкладке «Сборка» можно вставить SHA-256 и сверить его со снятыми образами. Совпавшее имя файла показывается, иначе «Ни один снятый образ не совпал».
  Verify: `firmware_hash`, `firmware_hash_check`, `DumpCatalog.matchHash`.
- [x] U22 — Кнопка «Обновить» на вкладке «Сборка» заново читает свойства, монтирование и список образов. Экспорт отчёта включает версии разделов, SELinux и монтирование.
  Verify: `firmware_refresh`, `FirmwareReport.format`.
- [x] U3 — В строке списка `/dev/` виден владелец узла из `ls -la` в виде `user:group`, перед правами и датой.
  Verify: `Data.LaCommand.parseResult`. Строка `brw-rw----  1 system radio  259,  17 2026-12-08 11:36 sda33` даёт info `system:radio  brw-rw----  2026-12-08 11:36`. Это поле `LsObj.info`, его показывает `TextView` `info` в `item_dev_block_ls.xml`.
