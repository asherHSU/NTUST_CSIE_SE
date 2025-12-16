package com.example.registersystem2.util.cameraScanner;

/**
 * 掃描操作完成後回呼給調用者的介面
 */
public interface ScannerCallBack {

    /**
     * 掃描成功完成
     * @param result 掃描結果 (例如 ID 字串)
     */
    void onScanSuccess(String result);

    /**
     * 掃描失敗或發生錯誤
     * @param errorMessage 錯誤訊息字串
     */
    void onScanFailure(String errorMessage);
}