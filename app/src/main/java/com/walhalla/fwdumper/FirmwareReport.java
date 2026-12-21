package com.walhalla.fwdumper;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import eu.chainfire.libsuperuser.Shell;

/**
 * Read-only firmware properties. Empty getprop values stay visible as an em dash.
 */
public final class FirmwareReport {

    public static final String[] FINGERPRINT_KEYS = {
            "ro.build.fingerprint",
            "ro.system.build.fingerprint",
            "ro.vendor.build.fingerprint",
            "ro.odm.build.fingerprint",
            "ro.bootimage.build.fingerprint"
    };

    public static final String[][] SECTIONS = {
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
                    "ro.board.platform",
                    "ro.product.cpu.abi",
                    "ro.product.first_api_level",
                    "ro.board.first_api_level",
                    "ro.treble.enabled",
                    "ro.vndk.version"},
            {"Версии разделов",
                    "ro.system.build.version.release",
                    "ro.vendor.build.version.release",
                    "ro.product.build.version.release",
                    "ro.odm.build.version.release",
                    "ro.system_ext.build.version.release",
                    "ro.bootimage.build.version.release",
                    "ro.system.build.version.security_patch",
                    "ro.vendor.build.security_patch",
                    "ro.product.build.version.security_patch",
                    "ro.bootimage.build.version.security_patch"},
            {"Загрузка",
                    "ro.build.ab_update",
                    "ro.virtual_ab.enabled",
                    "ro.boot.dynamic_partitions",
                    "ro.boot.slot_suffix",
                    "ro.boot.verifiedbootstate",
                    "ro.boot.vbmeta.device_state",
                    "ro.boot.flash.locked",
                    "ro.boot.warranty_bit",
                    "ro.boot.avb_version",
                    "ro.boot.vbmeta.avb_version",
                    "ro.boot.vbmeta.digest",
                    "ro.crypto.state",
                    "ro.crypto.type",
                    "ro.bootloader"},
            {"Серийные свойства",
                    "ro.serialno",
                    "ro.boot.serialno",
                    "ril.serialnumber"}
    };

    private static final Pattern PROP_LINE = Pattern.compile("^\\[(.+)]\\s*:\\s*\\[(.*)]$");

    private FirmwareReport() {
    }

    public static final class Snapshot {
        public final Map<String, String> fixed;
        public final Map<String, String> all;
        public final String cmdline;
        public final String mounts;
        public final String selinux;

        Snapshot(Map<String, String> fixed, Map<String, String> all, String cmdline,
                 String mounts, String selinux) {
            this.fixed = fixed;
            this.all = all;
            this.cmdline = cmdline;
            this.mounts = mounts;
            this.selinux = selinux;
        }

        public String value(String key) {
            String value = fixed.get(key);
            if (value == null || value.isEmpty()) {
                value = all.get(key);
            }
            if (value == null || value.isEmpty()) {
                return "—";
            }
            return value;
        }
    }

    public static Snapshot loadSnapshot() {
        Map<String, String> fixed = readFixed();
        Map<String, String> all = readAll();
        for (Map.Entry<String, String> entry : all.entrySet()) {
            if (!fixed.containsKey(entry.getKey()) || fixed.get(entry.getKey()).isEmpty()) {
                if (fixed.containsKey(entry.getKey())) {
                    fixed.put(entry.getKey(), entry.getValue());
                }
            }
        }
        return new Snapshot(fixed, all, readCmdline(), readMounts(), readSelinux());
    }

    public static String load() {
        return format(loadSnapshot());
    }

    public static String format(Snapshot snapshot) {
        StringBuilder report = new StringBuilder();
        report.append("Android ").append(snapshot.value("ro.build.version.release"))
                .append("  SDK ").append(snapshot.value("ro.build.version.sdk")).append("\n");
        report.append(snapshot.value("ro.product.model")).append(" · ")
                .append(snapshot.value("ro.product.device")).append("\n");
        report.append("slot ").append(snapshot.value("ro.boot.slot_suffix"))
                .append(" · verified ").append(snapshot.value("ro.boot.verifiedbootstate"))
                .append(" · ").append(snapshot.value("ro.boot.vbmeta.device_state")).append("\n");
        report.append("cmdline: ").append(snapshot.cmdline.isEmpty() ? "—" : snapshot.cmdline).append("\n");
        report.append("selinux: ").append(snapshot.selinux.isEmpty() ? "—" : snapshot.selinux).append("\n");
        report.append(partitionSummary(snapshot)).append("\n");
        report.append(snapshot.mounts.isEmpty() ? "mounts: —" : snapshot.mounts).append("\n\n");
        for (String[] section : SECTIONS) {
            report.append(section[0]).append('\n');
            for (int i = 1; i < section.length; i++) {
                String key = section[i];
                report.append(key).append('\n').append(snapshot.value(key)).append("\n\n");
            }
        }
        return report.toString().trim();
    }

    public static String fingerprintStatus(Snapshot snapshot) {
        String base = raw(snapshot, "ro.build.fingerprint");
        int present = 0;
        int differ = 0;
        StringBuilder names = new StringBuilder();
        for (String key : FINGERPRINT_KEYS) {
            String value = raw(snapshot, key);
            if (value.isEmpty()) {
                continue;
            }
            present++;
            if (!base.isEmpty() && !base.equals(value)) {
                differ++;
                if (names.length() > 0) {
                    names.append(", ");
                }
                names.append(key);
            }
        }
        if (present == 0) {
            return "empty";
        }
        if (differ == 0) {
            return "match";
        }
        return names.toString();
    }

    private static String raw(Snapshot snapshot, String key) {
        String value = snapshot.fixed.get(key);
        if (value == null || value.isEmpty()) {
            value = snapshot.all.get(key);
        }
        return value == null ? "" : value.trim();
    }

    private static Map<String, String> readFixed() {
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
        for (String key : keys) {
            values.put(key, "");
        }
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
        return values;
    }

    private static Map<String, String> readAll() {
        Map<String, String> values = new LinkedHashMap<>();
        List<String> lines = Shell.SH.run("getprop");
        if (lines == null) {
            return values;
        }
        for (String line : lines) {
            Matcher matcher = PROP_LINE.matcher(line.trim());
            if (matcher.matches()) {
                values.put(matcher.group(1), matcher.group(2));
            }
        }
        return values;
    }

    public static String partitionSummary(Snapshot snapshot) {
        String[] parts = {"system", "vendor", "product", "odm", "system_ext", "bootimage"};
        StringBuilder text = new StringBuilder();
        for (String part : parts) {
            if (text.length() > 0) {
                text.append('\n');
            }
            text.append(part)
                    .append("  Android ").append(snapshot.value("ro." + part + ".build.version.release"))
                    .append("  patch ").append(patchOf(snapshot, part));
        }
        return text.toString();
    }

    public static String patchOf(Snapshot snapshot, String part) {
        String direct = raw(snapshot, "ro." + part + ".build.security_patch");
        if (!direct.isEmpty()) {
            return direct;
        }
        String versioned = raw(snapshot, "ro." + part + ".build.version.security_patch");
        return versioned.isEmpty() ? "—" : versioned;
    }

    public static String releaseMismatch(Snapshot snapshot) {
        String system = raw(snapshot, "ro.system.build.version.release");
        if (system.isEmpty()) {
            system = raw(snapshot, "ro.build.version.release");
        }
        StringBuilder differ = new StringBuilder();
        String[] parts = {"vendor", "product", "odm", "system_ext", "bootimage"};
        for (String part : parts) {
            String release = raw(snapshot, "ro." + part + ".build.version.release");
            if (!system.isEmpty() && !release.isEmpty() && !system.equals(release)) {
                if (differ.length() > 0) {
                    differ.append(", ");
                }
                differ.append(part).append(" ").append(release);
            }
        }
        return differ.toString();
    }

    private static String readCmdline() {
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/cmdline"))) {
            String line = reader.readLine();
            if (line != null && !line.trim().isEmpty()) {
                return line.trim();
            }
        } catch (IOException ignored) {
        }
        List<String> lines = Shell.SH.run("cat /proc/cmdline");
        if (lines != null && !lines.isEmpty() && lines.get(0) != null) {
            String line = lines.get(0).trim();
            if (!line.isEmpty() && !line.contains("Permission denied")) {
                return line;
            }
        }
        return "";
    }

    private static String readSelinux() {
        List<String> lines = Shell.SH.run("getenforce");
        if (lines == null || lines.isEmpty() || lines.get(0) == null) {
            return "";
        }
        String line = lines.get(0).trim();
        if (line.isEmpty() || line.contains("not found") || line.contains("Permission denied")) {
            return "";
        }
        return line;
    }

    private static String readMounts() {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/mounts"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String shown = mountLine(line);
                if (shown == null) {
                    continue;
                }
                if (text.length() > 0) {
                    text.append('\n');
                }
                text.append(shown);
            }
        } catch (IOException ignored) {
        }
        return text.toString();
    }

    static String mountLine(String line) {
        String[] cols = line.trim().split("\\s+");
        if (cols.length < 4) {
            return null;
        }
        String device = cols[0];
        String point = cols[1];
        String fs = cols[2];
        String opts = cols[3];
        if ("overlay".equals(fs) || "tmpfs".equals(fs) || "proc".equals(fs) || "sysfs".equals(fs)
                || "fuse".equals(fs) || "incremental-fs".equals(fs) || point.startsWith("/apex")
                || point.startsWith("/bootstrap-apex") || point.startsWith("/data_mirror")
                || point.startsWith("/data/app") || point.startsWith("/data/incremental")
                || point.startsWith("/mnt/installer") || point.startsWith("/mnt/user")
                || point.startsWith("/mnt/pass_through") || point.startsWith("/mnt/androidwritable")) {
            return null;
        }
        if (!(device.startsWith("/dev/block") || "/".equals(point) || point.startsWith("/mnt/vendor")
                || point.startsWith("/vendor") || point.equals("/metadata") || point.equals("/data")
                || point.equals("/cache") || point.equals("/efs") || point.equals("/omr")
                || point.equals("/persist"))) {
            return null;
        }
        String mode = opts.startsWith("ro") ? "ro" : "rw";
        return point + "  " + fs + "  " + mode + "  " + device;
    }
}
