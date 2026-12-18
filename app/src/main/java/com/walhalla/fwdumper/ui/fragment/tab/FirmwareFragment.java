package com.walhalla.fwdumper.ui.fragment.tab;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.walhalla.fwdumper.FirmwareReport;
import com.walhalla.fwdumper.R;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class FirmwareFragment extends Fragment {

    private TextView firmwareText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_firmware, container, false);
        firmwareText = view.findViewById(R.id.firmware_text);
        firmwareText.setText(R.string.firmware_loading);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        new Thread(() -> {
            String report = FirmwareReport.load();
            if (!isAdded()) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (firmwareText != null) {
                    firmwareText.setText(report);
                }
            });
        }).start();
    }
}
