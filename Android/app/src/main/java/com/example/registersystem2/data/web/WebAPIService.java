package com.example.registersystem2.data.web;

/**
 * 取得資料的介面
 */
public interface WebAPIService {
    void setBaseUrl(String ip, int port);

    /**
     * 取得所有資料
     * @return 資料字串(Json格式)
     */
    String fetchAllData();

    /**
     * 取得所有診間資料
     * @return 資料字串(Json格式)
     */
    String fetchClinicRoomList();

    /**
     * 取得該診間所有掛號資料
     * @param roomDataJson 要求的診間資料(Json格式)
     * @return 資料字串(Json格式)
     */
    String fetchClinicRoomDataById(String roomDataJson);

    /**
     * 上傳掛號資料變更至伺服器
     * @param registerDataJson 該筆資料(Json格式)
     * @return 執行結果(Json格式)
     */
    String uploadRegisterData(String registerDataJson);
}
