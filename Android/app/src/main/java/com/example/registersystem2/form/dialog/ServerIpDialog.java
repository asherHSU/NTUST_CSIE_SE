package com.example.registersystem2.form.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.registersystem2.R;

/**
 * 設定SeverIp視窗
 */
public final class ServerIpDialog extends DialogFragment {

    private ServerIpDialogListener listener;
    private EditText etxt_serverIp, etxt_serverPort;

    public static ServerIpDialog newInstance(ServerIpDialogListener listener) {
        ServerIpDialog fragment = new ServerIpDialog();
        fragment.listener = listener;
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        View view = inflater.inflate(R.layout.server_ip_dialog, null);

        etxt_serverIp = view.findViewById(R.id.etxt_serverIp);
        etxt_serverPort = view.findViewById(R.id.etxt_serverPort);

        etxt_serverIp.setText(listener.getServerIp());
        etxt_serverPort.setText(String.valueOf(listener.getServerPort()));

        builder.setView(view)
                .setTitle("伺服器設定")
                .setPositiveButton("確認", (dialog, id) -> onConfirmClicked())
                .setNegativeButton("取消", (dialog, id) -> dialog.cancel());

        return builder.create();
    }

    /**
     * 私有方法：處理確認按鈕點擊事件。
     */
    private void onConfirmClicked() {
        if (listener != null) {
            String ip = etxt_serverIp != null ? etxt_serverIp.getText().toString() : "";
            int port = etxt_serverPort != null ? Integer.parseInt(etxt_serverPort.getText().toString()) : 0;
            listener.setServerIp(ip, port);
        }
    }
}