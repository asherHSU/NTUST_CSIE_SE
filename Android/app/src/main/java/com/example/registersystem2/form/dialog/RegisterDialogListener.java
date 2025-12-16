package com.example.registersystem2.form.dialog;

/**
 * RegisterDialog的Listener介面
 */
public interface RegisterDialogListener {
    /**
     * 報到按鈕按下後
     * @param patientHumanId 該病人之身分證字號
     */
    void onRegister(String patientHumanId);

    void onStartScanning();

    void onStopScanning();
}