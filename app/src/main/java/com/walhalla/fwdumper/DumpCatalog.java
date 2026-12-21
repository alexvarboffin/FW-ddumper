package com.walhalla.fwdumper;

import android.content.Context;

import com.walhalla.common.FileUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public final class DumpCatalog {

    private DumpCatalog() {
    }

    public static String describe(Context context) {
        File dir = new File(FileUtil.extOutRoot(context));
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return context.getString(R.string.firmware_dumps_empty);
        }
        Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        StringBuilder text = new StringBuilder();
        DateFormat dates = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
        int shown = 0;
        for (File file : files) {
            if (!file.isFile()) {
                continue;
            }
            if (shown > 0) {
                text.append('\n');
            }
            text.append(file.getName())
                    .append("  ")
                    .append(sizeLabel(file.length()))
                    .append("  ")
                    .append(dates.format(new Date(file.lastModified())));
            shown++;
        }
        if (shown == 0) {
            return context.getString(R.string.firmware_dumps_empty);
        }
        return text.toString();
    }

    public static String matchHash(Context context, String expected) throws IOException, NoSuchAlgorithmException {
        String want = expected == null ? "" : expected.trim().toLowerCase(Locale.US).replace(" ", "");
        File dir = new File(FileUtil.extOutRoot(context));
        File[] files = dir.listFiles();
        if (want.isEmpty() || files == null) {
            return "";
        }
        StringBuilder matched = new StringBuilder();
        for (File file : files) {
            if (!file.isFile() || file.getName().endsWith(".txt")) {
                continue;
            }
            if (want.equals(sha256(file))) {
                if (matched.length() > 0) {
                    matched.append(", ");
                }
                matched.append(file.getName());
            }
        }
        return matched.toString();
    }

    public static String sha256(File file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[64 * 1024];
        try (FileInputStream in = new FileInputStream(file)) {
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        byte[] hash = digest.digest();
        StringBuilder hex = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            hex.append(String.format(Locale.US, "%02x", b));
        }
        return hex.toString();
    }

    public static String sizeLabel(long bytes) {
        double gib = 1024d * 1024d * 1024d;
        double mib = 1024d * 1024d;
        if (bytes >= gib) {
            return String.format(Locale.US, "%.1f GB", bytes / gib);
        }
        if (bytes >= mib) {
            return String.format(Locale.US, "%.1f MB", bytes / mib);
        }
        if (bytes >= 1024) {
            return (bytes / 1024) + " KB";
        }
        return bytes + " B";
    }
}
