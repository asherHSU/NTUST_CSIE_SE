package com.example.registersystem2.util.cameraScanner;

/**
 * 定義ID條碼掃描器的介面(目前未規劃)
 */
public interface IdCardScanner {

    /**
     * 開始掃描過程
     */
    void startScan();

    /**
     * 停止掃描過程
     */
    void stopScan();

}