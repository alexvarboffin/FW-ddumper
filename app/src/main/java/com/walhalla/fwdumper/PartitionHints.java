package com.walhalla.fwdumper;

import android.content.Context;

import java.util.Locale;

public final class PartitionHints {

    private PartitionHints() {
    }

    public static String of(Context context, String rawName) {
        if (context == null || rawName == null) {
            return null;
        }
        String name = rawName;
        if (name.endsWith(".img") || name.endsWith(".bin")) {
            name = name.substring(0, name.length() - 4);
        }
        if (name.endsWith("_a") || name.endsWith("_b")) {
            name = name.substring(0, name.length() - 2);
        }
        boolean ru = "ru".equals(Locale.getDefault().getLanguage());
        switch (name) {
            case "boot":
                return ru ? "ядро и ramdisk" : "kernel and ramdisk";
            case "init_boot":
                return ru ? "ramdisk первого этапа" : "first-stage ramdisk";
            case "vendor_boot":
                return ru ? "ramdisk vendor" : "vendor ramdisk";
            case "recovery":
                return ru ? "режим восстановления" : "recovery";
            case "vbmeta":
            case "vbmeta_system":
            case "vbmeta_vendor":
                return ru ? "подпись verified boot" : "verified boot metadata";
            case "dtbo":
                return ru ? "дерево устройств" : "device tree overlay";
            case "super":
                return ru ? "динамические разделы" : "dynamic partitions";
            case "system":
                return ru ? "система Android" : "Android system";
            case "system_ext":
                return ru ? "расширение system" : "system extension";
            case "vendor":
                return ru ? "файлы производителя" : "vendor files";
            case "product":
                return ru ? "раздел product" : "product partition";
            case "odm":
                return ru ? "раздел ODM" : "ODM partition";
            case "userdata":
                return ru ? "данные пользователя" : "user data";
            case "metadata":
                return ru ? "метаданные шифрования" : "encryption metadata";
            case "persist":
                return ru ? "калибровка и постоянные данные" : "calibration and persistent data";
            case "modem":
            case "radio":
                return ru ? "прошивка модема" : "modem firmware";
            case "efs":
                return ru ? "служебный раздел EFS" : "EFS service partition";
            case "misc":
                return ru ? "служебные флаги загрузки" : "boot control flags";
            case "splash":
            case "logo":
                return ru ? "заставка загрузки" : "boot logo";
            case "lk":
            case "lk2":
                return ru ? "загрузчик LK" : "LK bootloader";
            case "preloader":
                return ru ? "предзагрузчик" : "preloader";
            case "nvram":
            case "nvdata":
            case "nvcfg":
            case "protect1":
            case "protect2":
                return ru ? "служебные данные модема" : "modem service data";
            default:
                return null;
        }
    }
}
