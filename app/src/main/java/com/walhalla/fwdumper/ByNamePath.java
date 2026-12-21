package com.walhalla.fwdumper;

import java.util.List;

import eu.chainfire.libsuperuser.Shell;

public final class ByNamePath {

    private static final String[] CANDIDATES = {
            "/dev/block/by-name",
            "/dev/block/bootdevice/by-name"
    };

    private ByNamePath() {
    }

    public static String resolve() {
        for (String path : CANDIDATES) {
            if (readable(path)) {
                return path;
            }
        }
        return null;
    }

    private static boolean readable(String path) {
        List<String> lines = Shell.SH.run("ls " + path);
        if (lines == null || lines.isEmpty()) {
            return false;
        }
        String joined = join(lines);
        return !joined.contains("Permission denied")
                && !joined.contains("No such file")
                && !joined.contains("Permission denial");
    }

    private static String join(List<String> lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append('\n');
        }
        return text.toString();
    }
}
