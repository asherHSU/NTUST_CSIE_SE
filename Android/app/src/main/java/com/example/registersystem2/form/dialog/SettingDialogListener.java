package com.example.registersystem2.form.dialog;

/**
 * SettingDialog的Listener介面
 */
public interface SettingDialogListener {
    /**
     * 呼叫設定伺服器IP視窗
     * @param severIpDialogListener 呼叫的設定伺服器IP視窗用Listener
     */
    void showIpSettingDialog( ServerIpDialogListener severIpDialogListener);

    /**
     * 呼叫設定操作靈敏度視窗
     * @param sensitivityDialogListener 呼叫的設定操作靈敏度視窗用Listener
     */
    void showOperationSensitivitySettingDialog(SensitivityDialogListener sensitivityDialogListener);
}