package com.example.registersystem2.form.main;

/**
 * 主畫面使用者操作Listener
 */
public interface MainActionListener {

    void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults);

    /**
     * 呼叫報到Dialog
     */
    void showRegisterDialog();

    /**
     * 呼叫設定Dialog
     */
    void showSettingsDialog();

    /**
     * 下一間診間
     */
    void nextClinicRoom();

    /**
     * 上一間診間
     */
    void previousClinicRoom();

    /**
     * 主畫面取得焦點時調用
     */
    void onResume();

    /**
     * 主畫面失去焦點時調用
     */
    void onPause();

    /**
     * 主畫面銷毀時調用
     */
    void onDestroy();
}
