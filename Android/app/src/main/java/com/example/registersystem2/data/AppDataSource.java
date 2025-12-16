package com.example.registersystem2.data;

import android.util.Log;

import com.example.registersystem2.data.databaseModel.ClinicRoom;
import com.example.registersystem2.data.databaseModel.DatabaseEntity;
import com.example.registersystem2.data.databaseModel.Doctor;
import com.example.registersystem2.data.databaseModel.DoctorRoomAssociation;
import com.example.registersystem2.data.databaseModel.Patient;
import com.example.registersystem2.data.databaseModel.RegisterData;
import com.example.registersystem2.data.databaseModel.RegisterStatus;
import com.example.registersystem2.data.databaseModel.Subject;
import com.example.registersystem2.data.web.WebAPIService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 儲存應用程式資料的物件實作
 */
public final class AppDataSource implements DataRepository {

    private final RuntimeDataStorage runtimeDataStorage;
    private final DatabaseEntity database;
    private final WebAPIService webApiService;

    /**
     * 上傳掛號請求的json檔format
     */
    private static final String registerRequestPattern = "{\n\t\"data\": {\n\t\t\"Patient\": {\n\t\t\t\"id\": %d\n\t\t},\n\t\t\"ClinicRoom\": {\n\t\t\t\"id\": %d\n\t\t}\n\t}\n}";

    /**
     * 上傳取得診間資料請求的json檔format
     */
    private static final String reloadClinicRoomDataRequestPattern = "{\n\t\"data\": {\n\t\t\"ClinicRoom\": {\n\t\t\t\"id\": %d\n\t\t}\n\t}\n}";

    public AppDataSource(RuntimeDataStorage runtimeDataStorage,
                         DatabaseEntity database,
                         WebAPIService webApiService) {
        this.runtimeDataStorage = runtimeDataStorage;
        this.database = database;
        this.webApiService = webApiService;
    }

    @Override
    public int getOperationSensitivity() {
        return runtimeDataStorage.getOperationSensitivity();
    }

    @Override
    public void setOperationSensitivity(int sensitivity) {
        runtimeDataStorage.setOperationSensitivity(sensitivity);
    }

    @Override
    public void increaseOperationSensitivity(int amount) {
        runtimeDataStorage.setOperationSensitivity(runtimeDataStorage.getOperationSensitivity() + amount);
    }

    @Override
    public void decreaseOperationSensitivity(int amount) {
        runtimeDataStorage.setOperationSensitivity(runtimeDataStorage.getOperationSensitivity() - amount);
    }

    @Override
    public String getSeverIp() {
        return runtimeDataStorage.getServerIp();
    }

    @Override
    public ActionResponse setSeverIp(String ip) {
        if (runtimeDataStorage.setServerIp(ip))
            return new ActionResponse(true, null);
        else
            return new ActionResponse(false, "Invalid IP");
    }

    @Override
    public int getSeverPort() {
        return runtimeDataStorage.getServerPort();
    }

    @Override
    public ActionResponse setSeverPort(int port) {
        if (runtimeDataStorage.setServerPort(port))
            return new ActionResponse(true, null);
        else
            return new ActionResponse(false, "Invalid Port");
    }

    @Override
    public List<ClinicRoom> getClinicRoomList() {
        return database.getClinicRoomList();
    }

    @Override
    public List<RegisterData> getRegisterDatasOfClinicRoom(ClinicRoom room) {
        Doctor doctor = database.getDoctorByClinicRoom(room);
        List<RegisterData> result = new ArrayList<>();

        for (RegisterData data : database.getRegisterDataList())
            if (data.getDoctor().getId() == doctor.getId())
                result.add(data);

        return result;
    }

    @Override
    public Doctor getDoctorByClinicRoom(ClinicRoom room) {
        return database.getDoctorByClinicRoom(room);
    }

    @Override
    public RegisterStatus getRegisterStatusByValue(String value) {
        if (database == null)
            return null;
        else
            for (RegisterStatus status : database.getRegisterStatusList())
                if (status.getName().equals(value))
                    return status;

        return null;
    }

    @Override
    public ActionResponse register(String patientHumanId, ClinicRoom clinicRoom) {
        Patient patient = null;

        for (Patient p : database.getPatientList())
            if (p.getHumanId().equals(patientHumanId))
                patient = p;

        if (patient == null)
            return new ActionResponse(false, "查無病患資料");

        for (RegisterData data : getRegisterDatasOfClinicRoom(clinicRoom))
            if (data.getPatient().getId() == patient.getId() && (data.getStatus().getName().equals("未報到") || data.getStatus().getName().equals("已過號"))) {
                String resultJson = webApiService.uploadRegisterData(String.format(Locale.ROOT, registerRequestPattern, patient.getId(), clinicRoom.getId()));
                Gson gson = new Gson();
                NoneDataResponse response = gson.fromJson(resultJson, NoneDataResponse.class);

                if (response != null)
                    if (response.status.equals("success")) {
                        data.setStatus(database.getRegisterStatusByName("已報到"));
                        return new ActionResponse(true, null);
                    } else
                        switch (response.code) {
                            case 400:
                                return new ActionResponse(false, response.message);
                            default:
                                return new ActionResponse(false, "未知錯誤");
                        }
                else
                    return new ActionResponse(false, "未知錯誤");
            }

        return new ActionResponse(false, "查無掛號資料");
    }

    @Override
    public ActionResponse reloadClinicRoomData(ClinicRoom room) {
        webApiService.setBaseUrl(getSeverIp(), getSeverPort());
        String resultJson = webApiService.fetchClinicRoomDataById(String.format(Locale.ROOT, reloadClinicRoomDataRequestPattern, room.getId()));

        if (resultJson == null || resultJson.isEmpty())
            return new ActionResponse(false, "Failed to retrieve data from WebAPIService (JSON is null/empty).");

        try {
            GsonBuilder builder = new GsonBuilder().setLenient();
            builder.registerTypeAdapter(OffsetDateTime.class, new OffsetDateTimeAdapter());
            Gson gson = builder.create();
            ClinicRoomDataResponse response = gson.fromJson(resultJson, ClinicRoomDataResponse.class);

            if (response != null)
                if (response.status.equals("success")) {
                    if (response.data.clinicRoom.getId() != room.getId())
                        return new ActionResponse(false, "診間ID對應錯誤");

                    List<RegisterData> oldDatas = getRegisterDatasOfClinicRoom(room);
                    for (RegisterData data : oldDatas)
                        database.removeRegisterData(data);

                    for (RegisterData data : response.data.registerDataList) {
                        data.setStatus(database.getRegisterStatusById(data.getRegisterStatusId()));
                        data.setPatient(database.getPatientById(data.getPatientId()));
                        data.setDoctor(database.getDoctorById(data.getDoctorId()));
                        database.addRegisterData(data);
                    }

                    return new ActionResponse(true, null);
                } else {
                    Gson noneDataGson = new Gson();
                    NoneDataResponse noneDataResponse = noneDataGson.fromJson(resultJson, NoneDataResponse.class);

                    switch (noneDataResponse.code) {
                        case 400:
                            return new ActionResponse(false, noneDataResponse.message);
                        default:
                            return new ActionResponse(false, "未知錯誤");
                    }
                }
            else
                return new ActionResponse(false, "未知錯誤");


        } catch (Exception e) {
            return new ActionResponse(false, "AppDataSource: 載入 JSON 數據時發生例外: " + e.getMessage());
        }
    }


    @Override
    public ActionResponse reloadClinicRoomList() {
        webApiService.setBaseUrl(getSeverIp(), getSeverPort());
        String resultJson = webApiService.fetchClinicRoomList();

        if (resultJson == null || resultJson.isEmpty())
            return new ActionResponse(false, "Failed to retrieve data from WebAPIService (JSON is null/empty).");

        try {
            Gson gson = new Gson();
            ClinicRoomListResponse response = gson.fromJson(resultJson, ClinicRoomListResponse.class);

            if (response != null)
                if (response.status.equals("success")) {
                    ClinicRoomListData data = response.getData();
                    List<ClinicRoom> oldDatas = database.getClinicRoomList();

                    for (ClinicRoom room : oldDatas)
                        database.removeClinicRoom(room);

                    for (ClinicRoom room : data.clinicRoomList) {
                        room.setSubject(database.getSubjectById(room.getSubjectId()));
                        database.addClinicRoom(room);
                    }

                    return new ActionResponse(true, null);
                } else {
                    Gson noneDataGson = new Gson();
                    NoneDataResponse noneDataResponse = noneDataGson.fromJson(resultJson, NoneDataResponse.class);

                    switch (noneDataResponse.code) {
                        case 400:
                            return new ActionResponse(false, noneDataResponse.message);
                        default:
                            return new ActionResponse(false, "未知錯誤");
                    }
                }
            else
                return new ActionResponse(false, "未知錯誤");

        } catch (Exception e) {
            return new ActionResponse(false, "AppDataSource: 載入 JSON 數據時發生例外: " + e.getMessage());
        }

    }

    @Override
    public ActionResponse reloadDataBase() {
        webApiService.setBaseUrl(getSeverIp(), getSeverPort());
        String resultJson = webApiService.fetchAllData();

        if (resultJson == null || resultJson.isEmpty())
            return new ActionResponse(false, "Failed to retrieve data from WebAPIService (JSON is null/empty).");

        try {
            GsonBuilder gsonBuilder = new GsonBuilder().setLenient();
            gsonBuilder.registerTypeAdapter(OffsetDateTime.class, new OffsetDateTimeAdapter());
            gsonBuilder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
            Gson gson = gsonBuilder.create();

            DatabaseResponse response = gson.fromJson(resultJson, DatabaseResponse.class);

            if (response != null)
                if (response.status.equals("success")) {
                    DatabaseData data = response.getData();
                    database.clearData();
                    injectDataToDatabase(data);

                    return new ActionResponse(true, null);
                } else {
                    Gson noneDataGson = new Gson();
                    NoneDataResponse noneDataResponse = noneDataGson.fromJson(resultJson, NoneDataResponse.class);

                    switch (noneDataResponse.code) {
                        case 400:
                            return new ActionResponse(false, noneDataResponse.message);
                        default:
                            return new ActionResponse(false, "未知錯誤");
                    }
                }
            else
                return new ActionResponse(false, "未知錯誤");

        } catch (Exception e) {
            return new ActionResponse(false, "AppDataSource: 載入 JSON 數據時發生例外: " + e.getMessage());
        }
    }

    /**
     * 執行兩階段注入：
     * Phase 1: 注入基礎數據 (Level 0)。
     * Phase 2: 遍歷 Level 1/2 數據，手動綁定物件，並注入。
     */
    private void injectDataToDatabase(DatabaseData data) {
        if (data.registerStatusList != null)
            data.registerStatusList.forEach(database::addRegisterStatus);

        if (data.subjectList != null)
            data.subjectList.forEach(database::addSubject);

        if (data.doctorList != null)
            data.doctorList.forEach(database::addDoctor);

        if (data.patientList != null)
            data.patientList.forEach(database::addPatient);

        if (data.clinicRoomList != null)
            for (ClinicRoom room : data.clinicRoomList) {
                room.setSubject(database.getSubjectById(room.getSubjectId()));
                database.addClinicRoom(room);
            }

        if (data.doctorClinicRelationList != null)
            for (DoctorRoomAssociation association : data.doctorClinicRelationList) {
                association.setDoctor(database.getDoctorById(association.getDoctorId()));
                association.setClinicRoom(database.getClinicRoomById(association.getClinicRoomId()));
                database.addDoctorRoomAssociation(association);
            }

        if (data.registerDataList != null)
            for (RegisterData registerData : data.registerDataList) {
                registerData.setPatient(database.getPatientById(registerData.getPatientId()));
                registerData.setDoctor(database.getDoctorById(registerData.getDoctorId()));
                registerData.setStatus(database.getRegisterStatusById(registerData.getRegisterStatusId()));
                database.addRegisterData(registerData);
            }
    }

    /**
     * OffsetDateTime 反序列化器
     */
    private static class OffsetDateTimeAdapter extends TypeAdapter<OffsetDateTime> {
        @Override
        public void write(JsonWriter out, OffsetDateTime value) throws IOException {
            if (value != null)
                out.value(value.toString());
            else
                out.nullValue();

        }

        @Override
        public OffsetDateTime read(JsonReader in) throws IOException {
            String timeString = in.nextString();
            try {
                return OffsetDateTime.parse(timeString);
            } catch (DateTimeParseException e) {
                throw new IOException("Failed to parse OffsetDateTime: " + timeString + " (Expected format: 2025-11-16T09:00:00+08:00)", e);
            }
        }
    }

    /**
     * LocalDate 反序列化器
     */
    private static class LocalDateAdapter extends TypeAdapter<LocalDate> {
        @Override
        public void write(JsonWriter out, LocalDate value) throws IOException {
            if (value != null)
                out.value(value.toString());
            else
                out.nullValue();
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            String dateString = in.nextString();
            try {
                return LocalDate.parse(dateString);
            } catch (DateTimeParseException e) {
                throw new IOException("Failed to parse LocalDate: " + dateString, e);
            }
        }
    }

    /**
     * 無資料回應物件
     */
    private static class NoneDataResponse {
        private String status;
        private int code;
        private String message;
    }

    /**
     * 取得診間資料回應物件
     */
    private static class ClinicRoomDataResponse {
        private String status;
        private int code;
        private ClinicRoomData data;

        public String getStatus() {
            return status;
        }

        public ClinicRoomData getData() {
            return data;
        }
    }

    /**
     * 取得診間資料數據物件
     */
    private static class ClinicRoomData {
        @SerializedName("ClinicRoom")
        private ClinicRoom clinicRoom;
        @SerializedName("RegisterData")
        private List<RegisterData> registerDataList;
    }

    /**
     * 取得診間列表回應物件
     */
    private static class ClinicRoomListResponse {
        private String status;
        private int code;
        private ClinicRoomListData data;

        public String getStatus() {
            return status;
        }

        public ClinicRoomListData getData() {
            return data;
        }
    }

    /**
     * 取得診間列表數據物件
     */
    private static class ClinicRoomListData {
        @SerializedName("ClinicRoom")
        private List<ClinicRoom> clinicRoomList;
    }


    /**
     * 資料庫回應物件
     */
    private static class DatabaseResponse {
        private String status;
        private int code;
        private DatabaseData data;

        public String getStatus() {
            return status;
        }

        public DatabaseData getData() {
            return data;
        }
    }

    /**
     * 資料庫數據物件
     */
    private static class DatabaseData {
        @SerializedName("RegisterStatus")
        private List<RegisterStatus> registerStatusList;

        @SerializedName("Subject")
        private List<Subject> subjectList;

        @SerializedName("ClinicRoom")
        private List<ClinicRoom> clinicRoomList;

        @SerializedName("Doctor")
        private List<Doctor> doctorList;

        @SerializedName("DoctorClinicRelation")
        private List<DoctorRoomAssociation> doctorClinicRelationList;

        @SerializedName("Patient")
        private List<Patient> patientList;

        @SerializedName("RegisterData")
        private List<RegisterData> registerDataList;
    }
}
