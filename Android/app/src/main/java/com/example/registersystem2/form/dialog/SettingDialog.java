package com.example.registersystem2.form.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

/**
 * 呼叫其他設定用視窗的總設定視窗
 */
public final class SettingDialog extends DialogFragment {

    private SettingDialogListener listener;
    private ServerIpDialogListener severIpDialogListener;
    private SensitivityDialogListener sensitivityDialogListener;

    public static SettingDialog newInstance(SettingDialogListener listener, ServerIpDialogListener severIpDialogListener, SensitivityDialogListener sensitivityDialogListener) {
        SettingDialog dialog = new SettingDialog();
        dialog.listener = listener;
        dialog.severIpDialogListener = severIpDialogListener;
        dialog.sensitivityDialogListener = sensitivityDialogListener;
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        final String[] options = {"伺服器IP", "操作靈敏度"};

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("設定")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            onIpSettingClicked();
                            break;
                        case 1:
                            onOperationSensitivitySettingClicked();
                            break;
                    }
                })
                .setNegativeButton("取消", (dialog, which) -> dialog.cancel());

        return builder.create();
    }

    private void onIpSettingClicked() {
        if (listener != null) {
            listener.showIpSettingDialog(severIpDialogListener);
        }
    }

    private void onOperationSensitivitySettingClicked() {
        if (listener != null) {
            listener.showOperationSensitivitySettingDialog(sensitivityDialogListener);
        }
    }
}