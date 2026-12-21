package com.walhalla.fwdumper.ui.fragment.tab;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.walhalla.common.FileUtil;
import com.walhalla.fwdumper.DumpCatalog;
import com.walhalla.fwdumper.FirmwareReport;
import com.walhalla.fwdumper.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class FirmwareFragment extends Fragment {

    private TextView loading;
    private View body;
    private TextView androidView;
    private TextView sdkView;
    private TextView patchView;
    private TextView deviceView;
    private TextView bootView;
    private TextView fingerprintsView;
    private TextView cmdlineView;
    private TextView preflashView;
    private TextView versionsView;
    private TextView mountsView;
    private TextView dumpList;
    private TextView hashResult;
    private EditText search;
    private EditText hashInput;
    private LinearLayout rows;
    private FirmwareReport.Snapshot snapshot;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_firmware, container, false);
        loading = view.findViewById(R.id.firmware_loading);
        body = view.findViewById(R.id.firmware_body);
        androidView = view.findViewById(R.id.firmware_android);
        sdkView = view.findViewById(R.id.firmware_sdk);
        patchView = view.findViewById(R.id.firmware_patch);
        deviceView = view.findViewById(R.id.firmware_device);
        bootView = view.findViewById(R.id.firmware_boot);
        fingerprintsView = view.findViewById(R.id.firmware_fingerprints);
        cmdlineView = view.findViewById(R.id.firmware_cmdline);
        preflashView = view.findViewById(R.id.firmware_preflash);
        versionsView = view.findViewById(R.id.firmware_versions);
        mountsView = view.findViewById(R.id.firmware_mounts);
        dumpList = view.findViewById(R.id.firmware_dump_list);
        hashResult = view.findViewById(R.id.firmware_hash_result);
        search = view.findViewById(R.id.firmware_search);
        hashInput = view.findViewById(R.id.firmware_hash);
        rows = view.findViewById(R.id.firmware_rows);
        Button export = view.findViewById(R.id.firmware_export);
        export.setOnClickListener(v -> exportReport());
        view.findViewById(R.id.firmware_refresh).setOnClickListener(v -> reload());
        view.findViewById(R.id.firmware_hash_check).setOnClickListener(v -> compareHash());
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                bindRows();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        reload();
    }

    private void reload() {
        if (loading != null) {
            loading.setVisibility(View.VISIBLE);
        }
        new Thread(() -> {
            FirmwareReport.Snapshot loaded = FirmwareReport.loadSnapshot();
            if (!isAdded()) {
                return;
            }
            requireActivity().runOnUiThread(() -> bind(loaded));
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        bindDumps();
    }

    private void bind(FirmwareReport.Snapshot loaded) {
        if (body == null) {
            return;
        }
        snapshot = loaded;
        loading.setVisibility(View.GONE);
        body.setVisibility(View.VISIBLE);
        androidView.setText(getString(R.string.firmware_android_value, loaded.value("ro.build.version.release")));
        sdkView.setText(getString(R.string.firmware_sdk_value, loaded.value("ro.build.version.sdk")));
        patchView.setText(getString(R.string.firmware_patch_value, loaded.value("ro.build.version.security_patch")));
        deviceView.setText(loaded.value("ro.product.model") + " · " + loaded.value("ro.product.device"));
        String verified = loaded.value("ro.boot.verifiedbootstate");
        bootView.setText(getString(R.string.firmware_boot_value,
                loaded.value("ro.boot.slot_suffix"),
                verified,
                loaded.value("ro.boot.vbmeta.device_state")));
        bootView.setTextColor(verifiedColor(verified));
        bindFingerprints(loaded);
        cmdlineView.setText(loaded.cmdline.isEmpty() ? "—" : loaded.cmdline);
        bindPreflash(loaded);
        versionsView.setText(FirmwareReport.partitionSummary(loaded));
        String mismatch = FirmwareReport.releaseMismatch(loaded);
        if (!mismatch.isEmpty()) {
            versionsView.append("\n" + getString(R.string.firmware_versions_differ, mismatch));
            versionsView.setTextColor(0xFFB71C1C);
        } else {
            versionsView.append("\n" + getString(R.string.firmware_versions_same));
            versionsView.setTextColor(0xFF222222);
        }
        mountsView.setText(loaded.mounts.isEmpty() ? "—" : loaded.mounts);
        bindRows();
        bindDumps();
    }

    private void bindPreflash(FirmwareReport.Snapshot loaded) {
        String text = getString(R.string.firmware_boot_value,
                loaded.value("ro.boot.slot_suffix"),
                loaded.value("ro.boot.verifiedbootstate"),
                loaded.value("ro.boot.vbmeta.device_state"))
                + "\nflash.locked " + loaded.value("ro.boot.flash.locked")
                + " · A/B " + loaded.value("ro.build.ab_update")
                + " · virtual A/B " + loaded.value("ro.virtual_ab.enabled")
                + " · dynamic " + loaded.value("ro.boot.dynamic_partitions")
                + "\nAVB " + loaded.value("ro.boot.avb_version")
                + " · vbmeta AVB " + loaded.value("ro.boot.vbmeta.avb_version")
                + "\nvbmeta " + loaded.value("ro.boot.vbmeta.digest")
                + "\ncrypto " + loaded.value("ro.crypto.state")
                + " · " + loaded.value("ro.crypto.type")
                + " · SELinux " + (loaded.selinux.isEmpty() ? getString(R.string.firmware_selinux_denied) : loaded.selinux)
                + "\nplatform " + loaded.value("ro.board.platform")
                + " · first API " + loaded.value("ro.product.first_api_level")
                + " · VNDK " + loaded.value("ro.vndk.version")
                + " · Treble " + loaded.value("ro.treble.enabled")
                + "\n" + freeSpace();
        preflashView.setText(text);
    }

    private String freeSpace() {
        try {
            String out = FileUtil.extOutRoot(requireContext());
            FileUtil.makeDir(out);
            android.os.StatFs stat = new android.os.StatFs(out);
            return getString(R.string.dump_free_space, DumpCatalog.sizeLabel(stat.getAvailableBytes()));
        } catch (RuntimeException ignored) {
            return getString(R.string.dump_free_space, "—");
        }
    }

    private void compareHash() {
        String expected = hashInput.getText() == null ? "" : hashInput.getText().toString();
        if (expected.trim().isEmpty()) {
            hashResult.setText(R.string.firmware_hash_empty);
            return;
        }
        hashResult.setText(R.string.dump_hashing);
        new Thread(() -> {
            String matched;
            try {
                matched = DumpCatalog.matchHash(requireContext(), expected);
            } catch (Exception e) {
                matched = "";
            }
            String result = matched.isEmpty()
                    ? getString(R.string.firmware_hash_none)
                    : getString(R.string.firmware_hash_match, matched);
            if (!isAdded()) {
                return;
            }
            requireActivity().runOnUiThread(() -> hashResult.setText(result));
        }).start();
    }

    private void bindFingerprints(FirmwareReport.Snapshot loaded) {
        String status = FirmwareReport.fingerprintStatus(loaded);
        if ("match".equals(status)) {
            fingerprintsView.setText(R.string.firmware_fp_match);
            fingerprintsView.setTextColor(0xFF1B7A3A);
        } else if ("empty".equals(status)) {
            fingerprintsView.setText(R.string.firmware_fp_empty);
            fingerprintsView.setTextColor(0xFF004D60);
        } else {
            fingerprintsView.setText(getString(R.string.firmware_fp_differ, status));
            fingerprintsView.setTextColor(0xFFB71C1C);
        }
    }

    private void bindRows() {
        if (rows == null || snapshot == null || getContext() == null) {
            return;
        }
        rows.removeAllViews();
        String query = search.getText() == null ? "" : search.getText().toString().trim().toLowerCase(Locale.US);
        if (query.isEmpty()) {
            for (String[] section : FirmwareReport.SECTIONS) {
                addHeader(section[0]);
                for (int i = 1; i < section.length; i++) {
                    addRow(section[i], snapshot.value(section[i]));
                }
            }
            return;
        }
        int shown = 0;
        for (Map.Entry<String, String> entry : snapshot.all.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue() == null ? "" : entry.getValue();
            if (key.toLowerCase(Locale.US).contains(query) || value.toLowerCase(Locale.US).contains(query)) {
                addRow(key, value.isEmpty() ? "—" : value);
                shown++;
                if (shown >= 80) {
                    break;
                }
            }
        }
        if (shown == 0) {
            addHeader(getString(R.string.firmware_search_empty));
        }
    }

    private void addHeader(String text) {
        TextView header = new TextView(requireContext());
        header.setText(text);
        header.setTextColor(0xFF004D60);
        header.setTextSize(14);
        header.setPadding(4, 16, 4, 4);
        header.setTypeface(header.getTypeface(), android.graphics.Typeface.BOLD);
        rows.addView(header);
    }

    private void addRow(String key, String value) {
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_firmware_card);
        card.setPadding(12, 8, 12, 8);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = 6;
        card.setLayoutParams(params);
        TextView keyView = new TextView(requireContext());
        keyView.setText(key);
        keyView.setTextColor(0xFF767676);
        keyView.setTextSize(11);
        TextView valueView = new TextView(requireContext());
        valueView.setText(value);
        valueView.setTextColor(0xFF222222);
        valueView.setTextSize(13);
        valueView.setTextIsSelectable(true);
        card.addView(keyView);
        card.addView(valueView);
        rows.addView(card);
    }

    private void bindDumps() {
        if (dumpList == null || getContext() == null) {
            return;
        }
        dumpList.setText(DumpCatalog.describe(requireContext()));
    }

    private void exportReport() {
        if (snapshot == null || getContext() == null) {
            return;
        }
        String report = FirmwareReport.format(snapshot);
        File dir = new File(FileUtil.extOutRoot(requireContext()));
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File file = new File(dir, "firmware-report.txt");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(report.getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {
            Toast.makeText(getContext(), R.string.firmware_export_failed, Toast.LENGTH_SHORT).show();
        }
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, report);
        startActivity(Intent.createChooser(send, getString(R.string.firmware_export)));
    }

    private static int verifiedColor(String verified) {
        if ("green".equals(verified)) {
            return 0xFF1B7A3A;
        }
        if ("yellow".equals(verified) || "orange".equals(verified)) {
            return 0xFFE65100;
        }
        if ("red".equals(verified)) {
            return 0xFFB71C1C;
        }
        return 0xFF004D60;
    }
}
