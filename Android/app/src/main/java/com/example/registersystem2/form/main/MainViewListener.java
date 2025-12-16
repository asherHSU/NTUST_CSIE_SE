package com.example.registersystem2.form.main;

import java.util.List;

/**
 * 主畫面UI處理Listener
 */
public interface MainViewListener {
    /**
     * 更新連線狀態
     *
     * @param status 連線狀態
     */
    void updateConnectionStatus(ConnectionStatus status);

    /**
     * 更新等待名單
     *
     * @param serialNumbers         等待名單號碼
     * @param patientMaskedNames    等待名單患者姓名
     * @param patientMaskedHumanIds 等待名單患者身分證字號
     */
    void updateWaitList(List<Integer> serialNumbers, List<String> patientMaskedNames, List<String> patientMaskedHumanIds);

    /**
     * 更新過號名單
     *
     * @param serialNumbers         等待名單號碼
     * @param patientMaskedNames    等待名單患者姓名
     * @param patientMaskedHumanIds 等待名單患者身分證字號
     */
    void updatePassList(List<Integer> serialNumbers, List<String> patientMaskedNames, List<String> patientMaskedHumanIds);

    /**
     * 更新畫面上的診間資訊
     *
     * @param clinicRoomNumber 診間號碼
     * @param clinicRoomName   診間名稱
     * @param subject          診間科別
     * @param doctorName       診間醫師
     */
    void updateClinicRoomInformation(int clinicRoomNumber,String clinicRoomName , String subject, String doctorName);

    /**
     * 更新畫面上的目前患者資訊
     *
     * @param patientNumber 患者號碼
     * @param patientName   患者姓名
     */
    void updateCurrentPatientData(int patientNumber, String patientName);

    /**
     * 顯示Toast訊息
     *
     * @param msg 要顯示的訊息
     */
    void showToast(String msg);

    /**
     * 透過主執行緒操作
     *
     * @param action 要操作的行為
     */
    void runOnMainThread(Runnable action);
}
