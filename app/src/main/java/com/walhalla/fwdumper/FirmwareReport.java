package com.walhalla.fwdumper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import eu.chainfire.libsuperuser.Shell;

/**
 * Read-only firmware properties. Empty getprop values stay visible as an em dash.
 */
public final class FirmwareReport {

    private static final String[][] SECTIONS = {
            {"Сборка",
                    "ro.build.fingerprint",
                    "ro.system.build.fingerprint",
                    "ro.vendor.build.fingerprint",
                    "ro.odm.build.fingerprint",
                    "ro.bootimage.build.fingerprint",
                    "ro.build.display.id",
                    "ro.build.version.incremental",
                    "ro.build.version.release",
                    "ro.build.version.sdk",
                    "ro.build.version.security_patch",
                    "ro.build.type",
                    "ro.build.tags",
                    "ro.build.date",
                    "ro.build.flavor",
                    "ro.debuggable",
                    "ro.secure"},
            {"Устройство",
                    "ro.product.brand",
                    "ro.product.manufacturer",
                    "ro.product.model",
                    "ro.product.device",
                    "ro.product.name",
                    "ro.hardware",
                    "ro.boot.hardware",
                    "ro.product.cpu.abi"},
            {"Загрузка",
                    "ro.build.ab_update",
                    "ro.virtual_ab.enabled",
                    "ro.boot.slot_suffix",
                    "ro.boot.verifiedbootstate",
                    "ro.boot.vbmeta.device_state",
                    "ro.boot.flash.locked",
                    "ro.boot.warranty_bit",
                    "ro.bootloader"},
            {"Серийные свойства",
                    "ro.serialno",
                    "ro.boot.serialno",
                    "ril.serialnumber"}
    };

    private FirmwareReport() {
    }

    public static String load() {
        List<String> keys = new ArrayList<>();
        StringBuilder command = new StringBuilder();
        for (String[] section : SECTIONS) {
            for (int i = 1; i < section.length; i++) {
                if (command.length() > 0) {
                    command.append("; ");
                }
                String key = section[i];
                keys.add(key);
                command.append("echo ").append(key).append("=$(getprop ").append(key).append(")");
            }
        }
        Map<String, String> values = new LinkedHashMap<>();
        List<String> lines = Shell.SH.run(command.toString());
        if (lines != null) {
            for (String line : lines) {
                int split = line.indexOf('=');
                if (split <= 0) {
                    continue;
                }
                values.put(line.substring(0, split), line.substring(split + 1).trim());
            }
        }
        StringBuilder report = new StringBuilder();
        for (String[] section : SECTIONS) {
            report.append(section[0]).append('\n');
            for (int i = 1; i < section.length; i++) {
                String key = section[i];
                String value = values.get(key);
                if (value == null || value.isEmpty()) {
                    value = "—";
                }
                report.append(key).append('\n').append(value).append("\n\n");
            }
        }
        return report.toString().trim();
    }
}
