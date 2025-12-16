package com.example.registersystem2.data.web;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LocalTestingData implements WebAPIService {

    private final Context context;
    private static final String DEFAULT_FOLDER_PATH = "data";
    private static final String INITIAL_DATA = "initialData.json";
    private static final String FETCH_CLINIC_ROOM_LIST = "fetchClinicRoomList.json";
    private static final String SUCCESS = "success.json";
    private static final String ERROR = "error.json";
    private static final String IO_EXCEPTION_ERROR = "error_io_exception.json";
    private static final String FETCH_CLINIC_ROOM_DATA_PATTEN = "fetchClinicRoomData_response_%d.json";
    private boolean errorFlag = false;

    public LocalTestingData(Context context) {
        this.context = context;
    }

    public void setSimulatedError(boolean isError, String text) {
        this.errorFlag = isError;
        Log.e("LocalData","LocalTestingData: Simulated Error set to " + isError);
    }

    @Override
    public void setBaseUrl(String ip, int port) {

    }

    private boolean checkError() {
        return errorFlag;
    }

    @Override
    public String fetchAllData() {
        if (checkError()) return null;
        return readAssetFile(DEFAULT_FOLDER_PATH + "/" + INITIAL_DATA);
    }

    @Override
    public String fetchClinicRoomList() {
        if (checkError()) return null;
        return readAssetFile(DEFAULT_FOLDER_PATH + "/" + FETCH_CLINIC_ROOM_LIST);
    }

    @Override
    public String fetchClinicRoomDataById(String roomDataJson) {
        if (checkError()) return null;

        String regex = "\"id\"\\s*:\\s*(\\d+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(roomDataJson);
        int idValue = 0;

        if (matcher.find())
            idValue = Integer.parseInt(Objects.requireNonNull(matcher.group(1)));

        return readAssetFile(DEFAULT_FOLDER_PATH + "/" + String.format(Locale.ROOT, FETCH_CLINIC_ROOM_DATA_PATTEN, idValue));
    }

    @Override
    public String uploadRegisterData(String registerDataJson) {
        if (checkError())
            return readAssetFile(DEFAULT_FOLDER_PATH + "/" + ERROR);

        File downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);

        if (downloadDir == null || !downloadDir.exists() && !downloadDir.mkdirs()) {
            System.err.println("錯誤：無法存取或創建外部儲存空間的下載目錄。");
            return readAssetFile(DEFAULT_FOLDER_PATH + "/" + IO_EXCEPTION_ERROR);
        }

        String fileName = "registerRequest.json";
        File outputFile = new File(downloadDir, fileName);

        try {
            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                fos.write(registerDataJson.getBytes("UTF-8"));
            }

            Log.e("LocalData","成功寫入模擬請求到 (外部下載): " + outputFile.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
            return readAssetFile(DEFAULT_FOLDER_PATH + "/" + IO_EXCEPTION_ERROR);
        }

        return readAssetFile(DEFAULT_FOLDER_PATH + "/" + SUCCESS);
    }

    private String readAssetFile(String fileNameInAssets) {
        try (InputStream is = context.getAssets().open(fileNameInAssets)) {

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            int nRead;
            byte[] data = new byte[1024];

            while ((nRead = is.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();

            String json = buffer.toString("UTF-8");
            Log.e("LocalData","Loaded mock data from assets: " + fileNameInAssets);
            return json;

        } catch (IOException ex) {
            System.err.println("Error reading asset file: " + fileNameInAssets + " - " + ex.getMessage());
            return null;
        }
    }
}
