package com.example.registersystem2.form.dialog;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.example.registersystem2.R;
import com.example.registersystem2.data.databaseModel.Patient;
import com.example.registersystem2.util.cameraScanner.FrontCameraScanner;
import com.example.registersystem2.util.cameraScanner.IdCardScanner;
import com.example.registersystem2.util.cameraScanner.ScannerCallBack;

/**
 * 報到視窗
 */
public final class RegisterDialog extends DialogFragment implements ScannerCallBack {
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private RegisterDialogListener listener;
    private IdCardScanner scanner;
    private Button btn_openCamera;
    private TextView txt_patientHumanId;
    private androidx.camera.view.PreviewView previewView;
    private boolean isScanning = false;

    public static RegisterDialog newInstance(RegisterDialogListener listener) {
        RegisterDialog dialog = new RegisterDialog();
        dialog.listener = listener;
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.register_dialog, null);

        btn_openCamera = view.findViewById(R.id.btn_openCamera);
        txt_patientHumanId = view.findViewById(R.id.etxt_patientHumanId);
        previewView = view.findViewById(R.id.previewView);
        previewView.setVisibility(View.GONE);

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted)
                        startScanning();
                    else
                        Toast.makeText(requireContext(), "無權限無法使用相機", Toast.LENGTH_SHORT).show();
                }
        );

        scanner = new FrontCameraScanner(requireContext(), this, this, previewView);
        btn_openCamera.setOnClickListener(v -> onOpenCameraClicked());

        builder.setView(view)
                .setTitle("病患掛號")
                .setPositiveButton("確認", (dialog, id) -> onConfirmClicked(dialog))
                .setNegativeButton("取消", (dialog, id) -> onCancelClicked(dialog));

        return builder.create();
    }

    private void onCancelClicked(DialogInterface dialog) {
        dialog.cancel();
        stopScanning();
    }

    @Override
    public void onDestroyView() {
        scanner.stopScan();
        super.onDestroyView();
    }

    @Override
    public void onResume(){
        super.onResume();
        startScanning();
    }

    /**
     * 處理確認按鈕點擊事件
     */
    private void onConfirmClicked(DialogInterface dialog) {
        if (listener != null && txt_patientHumanId != null)
            listener.onRegister(txt_patientHumanId.getText().toString());
        dialog.cancel();
        stopScanning();
    }

    /**
     * 處理開啟鏡頭按鈕點擊事件
     */
    private void onOpenCameraClicked() {
        if (isScanning)
            stopScanning();
        else if (checkPermission())
            startScanning();
        else
            requestPermission();
    }

    /**
     * 掃描成功
     *
     * @param result 掃描結果 (例如 ID 字串)
     */
    @Override
    public void onScanSuccess(String result) {
        Activity activity = getActivity();

        if (activity != null)
            activity.runOnUiThread(() -> {
                if (Patient.isHumanIdValid(result)) {
                    if (txt_patientHumanId != null) {
                        txt_patientHumanId.setText(result);
                        dismiss();
                        if (listener != null && txt_patientHumanId != null)
                            listener.onRegister(txt_patientHumanId.getText().toString());
                        stopScanning();
                    }
                } else
                    Toast.makeText(activity, "條碼格式不符", Toast.LENGTH_SHORT).show();
            });

        stopScanning();
    }

    /**
     * 掃描失敗或發生錯誤
     *
     * @param errorMessage 錯誤訊息字串
     */
    @Override
    public void onScanFailure(String errorMessage) {
        Activity activity = getActivity();

        if (activity != null)
            activity.runOnUiThread(() -> {
                Toast.makeText(activity, "掃描失敗", Toast.LENGTH_SHORT).show();
                Log.d("Scanner", "onScanFailure: " + errorMessage);
            });

        stopScanning();
    }

    /**
     * 開啟掃描功能
     */
    private void startScanning() {
        listener.onStartScanning();
        previewView.setVisibility(View.VISIBLE);
        scanner.startScan();
        isScanning = true;
        btn_openCamera.setText("關閉鏡頭");
    }

    /**
     * 關閉掃描功能
     */
    private void stopScanning() {
        listener.onStopScanning();
        if (scanner != null)
            scanner.stopScan();

        previewView.setVisibility(View.GONE);
        isScanning = false;
        btn_openCamera.setText("開啟鏡頭掃描");
    }

    // ----- 處理權限 -----
    private boolean checkPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        requestPermissionLauncher.launch(Manifest.permission.CAMERA);
    }

}
