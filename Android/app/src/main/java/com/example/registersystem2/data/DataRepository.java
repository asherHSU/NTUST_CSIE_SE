package com.example.registersystem2.data;

import com.example.registersystem2.data.databaseModel.ClinicRoom;
import com.example.registersystem2.data.databaseModel.Doctor;
import com.example.registersystem2.data.databaseModel.RegisterData;
import com.example.registersystem2.data.databaseModel.RegisterStatus;

import java.util.List;

/**
 * 儲存應用程式資料的介面
 */
public interface DataRepository {

    int getOperationSensitivity();

    void setOperationSensitivity(int sensitivity);

    void increaseOperationSensitivity(int amount);

    void decreaseOperationSensitivity(int amount);

    String getSeverIp();

    ActionResponse setSeverIp(String ip);

    int getSeverPort();

    ActionResponse setSeverPort(int port);

    List<ClinicRoom> getClinicRoomList();

    Doctor getDoctorByClinicRoom(ClinicRoom room);

    RegisterStatus getRegisterStatusByValue(String value);

    /**
     * 取得該診間所有掛號資料
     * @param room 要求的診間
     * @return 資料字串(Json格式)
     */
    List<RegisterData> getRegisterDatasOfClinicRoom(ClinicRoom room);

    /**
     * 處理掛號資料
     * @param patientHumanId 病人身分證號
     * @param clinicRoom 目前診間
     * @return 是否成功
     */
    ActionResponse register(String patientHumanId, ClinicRoom clinicRoom);

    /**
     * 重新載入完整資料庫
     * @return 是否成功
     */
    ActionResponse reloadDataBase();

    /**
     * 重新載入診間列表
     * @return 是否成功
     */
    ActionResponse reloadClinicRoomList();

    /**
     * 重新載入診間資料
     * @param room 要求的診間
     * @return 是否成功
     */
    ActionResponse reloadClinicRoomData(ClinicRoom room);
}
