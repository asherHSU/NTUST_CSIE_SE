package com.example.registersystem2.form.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.registersystem2.R;

/**
 * 調整手勢操作靈敏度
 */
public final class SensitivityDialog extends DialogFragment {

    private SensitivityDialogListener listener;
    private Button btn_add5, btn_minus5,btn_add1, btn_minus1;
    private TextView txt_currentSensitivity;
    private int originalSensitivity;

    private static final String ARG_ORIGIN_SENSITIVITY = "originSensitivity";

    public static SensitivityDialog newInstance(int originSensitivity, SensitivityDialogListener listener) {
        SensitivityDialog fragment = new SensitivityDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_ORIGIN_SENSITIVITY, originSensitivity);
        fragment.setArguments(args);
        fragment.listener = listener;
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        originalSensitivity = getArguments() != null ? getArguments().getInt(ARG_ORIGIN_SENSITIVITY, 100) : 100;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.sensitivity_dialog, null);

        btn_add5 = view.findViewById(R.id.btn_add5);
        btn_minus5 = view.findViewById(R.id.btn_minus5);
        btn_add1 = view.findViewById(R.id.btn_add1);
        btn_minus1 = view.findViewById(R.id.btn_minus1);
        txt_currentSensitivity = view.findViewById(R.id.txt_sensitivity);

        btn_add5.setOnClickListener(v -> onAdd5Clicked());
        btn_minus5.setOnClickListener(v -> onMinus5Clicked());
        btn_add1.setOnClickListener(v -> onAdd1Clicked());
        btn_minus1.setOnClickListener(v -> onMinus1Clicked());

        builder.setView(view)
                .setTitle("操作靈敏度")
                .setPositiveButton("確認", (dialog, id) -> onConfirmClicked())
                .setNegativeButton("取消", (dialog, id) -> onCancelClicked());

        updateTextView();

        return builder.create();
    }

    private void updateTextView(){
        txt_currentSensitivity.setText(String.valueOf(listener.getOperationSensitivity()));
    }

    /**
     * 處理確認按鈕點擊事件，僅作關閉視窗用
     */
    private void onConfirmClicked() {
        // Dismiss the dialog
    }

    /**
     * 處理取消按鈕點擊事件，並回復原始靈敏度
     */
    private void onCancelClicked() {
        if (listener != null) {
            listener.cancelOriginalSensitivity(originalSensitivity);
            updateTextView();
        }
    }

    /**
     * 處理 +5 按鈕點擊事件
     */
    private void onAdd5Clicked() {
        if (listener != null) {
            listener.increaseOperationSensitivity(5);
            updateTextView();
        }
    }

    /**
     * 處理 -5 按鈕點擊事件
     */
    private void onMinus5Clicked() {
        if (listener != null) {
            listener.decreaseOperationSensitivity(5);
            updateTextView();
        }
    }

    /**
     * 處理 +1 按鈕點擊事件
     */
    private void onAdd1Clicked() {
        if (listener != null) {
            listener.increaseOperationSensitivity(1);
            updateTextView();
        }
    }

    /**
     * 處理 -1 按鈕點擊事件
     */
    private void onMinus1Clicked() {
        if (listener != null) {
            listener.decreaseOperationSensitivity(1);
            updateTextView();
        }
    }
}