package com.walhalla.fwdumper;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sizes from /proc/partitions. The third column is the number of 1024-byte blocks.
 */
public final class PartitionSizes {

    private static final Pattern LINE = Pattern.compile("^\\s*\\d+\\s+\\d+\\s+(\\d+)\\s+(\\S+)\\s*$");
    private static final Map<String, Long> KIB = new HashMap<>();

    private PartitionSizes() {
    }

    public static void refresh() {
        Map<String, Long> next = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(new File("/proc/partitions")))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher matcher = LINE.matcher(line.trim());
                if (matcher.matches()) {
                    next.put(matcher.group(2), Long.parseLong(matcher.group(1)));
                }
            }
        } catch (IOException ignored) {
        }
        synchronized (KIB) {
            KIB.clear();
            KIB.putAll(next);
        }
    }

    public static long bytes(String name, String location) {
        Long kib = lookup(name, location);
        if (kib == null || kib <= 0) {
            return -1;
        }
        return kib * 1024L;
    }

    public static String label(String name, String location) {
        Long kib = lookup(name, location);
        if (kib == null || kib <= 0) {
            return null;
        }
        return format(kib);
    }

    private static Long lookup(String name, String location) {
        synchronized (KIB) {
            if (location != null) {
                int slash = location.lastIndexOf('/');
                if (slash >= 0 && slash < location.length() - 1) {
                    Long byPath = KIB.get(location.substring(slash + 1));
                    if (byPath != null) {
                        return byPath;
                    }
                }
            }
            return name == null ? null : KIB.get(name);
        }
    }

    static String format(long kib) {
        double bytes = kib * 1024d;
        double gib = 1024d * 1024d * 1024d;
        double mib = 1024d * 1024d;
        if (bytes >= gib) {
            return trim(bytes / gib) + " GB";
        }
        if (bytes >= mib) {
            return trim(bytes / mib) + " MB";
        }
        return trim(kib) + " KB";
    }

    private static String trim(double value) {
        if (value >= 100 || Math.abs(value - Math.rint(value)) < 0.05) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }
}
