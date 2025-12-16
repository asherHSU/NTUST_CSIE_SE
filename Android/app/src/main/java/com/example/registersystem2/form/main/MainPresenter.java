package com.example.registersystem2.form.main;

import static androidx.core.content.ContextCompat.startActivity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;

import com.example.registersystem2.data.ActionResponse;
import com.example.registersystem2.data.DataRepository;
import com.example.registersystem2.data.databaseModel.ClinicRoom;
import com.example.registersystem2.data.databaseModel.RegisterData;
import com.example.registersystem2.form.dialog.RegisterDialog;
import com.example.registersystem2.form.dialog.RegisterDialogListener;
import com.example.registersystem2.form.dialog.SensitivityDialog;
import com.example.registersystem2.form.dialog.SensitivityDialogListener;
import com.example.registersystem2.form.dialog.ServerIpDialog;
import com.example.registersystem2.form.dialog.ServerIpDialogListener;
import com.example.registersystem2.form.dialog.SettingDialog;
import com.example.registersystem2.form.dialog.SettingDialogListener;
import com.example.registersystem2.util.floatingTouch.FloatingTouchController;
import com.example.registersystem2.util.floatingTouch.IFloatingTouch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 主畫面邏輯處理Presenter
 */
public final class MainPresenter implements MainActionListener {
    /**
     * WebAPI刷新間隔
     */
    public static final long API_REFRESH_INTERVAL = 3500;
    private static final Comparator<RegisterData> registerDataComparator = Comparator.comparing(RegisterData::getTime);
    /**
     * WebAPI是否正在刷新
     */
    private boolean isRefreshing = false;
    private int cycleCount = 0;
    private boolean initialDataLoaded = false;
    private Timer scheduler;
    private final DataRepository appData;
    private final MainViewListener viewListener;
    private final FragmentManager fragmentManager;
    private final ServerIpDialogListener severIpDialogListener;
    private final SensitivityDialogListener sensitivityDialogListener;
    private final RegisterDialogListener registerDialogListener;
    private final SettingDialogListener settingDialogListener;
    private ConnectionStatus connectionStatus = ConnectionStatus.DISCONNECTED;
    private ClinicRoom currentClinicRoom = null;
    private IFloatingTouch floatingTouchInterface;
    private static final int PERMISSION_REQUEST_CODE = 100;

    public MainPresenter(MainViewListener viewListener, DataRepository appData, FragmentManager fragmentManager) {
        this.viewListener = viewListener;

        if (!checkPermission()) {
            requestPermission();
        }

        this.appData = appData;
        this.fragmentManager = fragmentManager;
        this.severIpDialogListener = new ServerIpDialogHandler();
        this.sensitivityDialogListener = new SensitivityDialogHandler();
        this.registerDialogListener = new RegisterDialogHandler();
        this.settingDialogListener = new SettingDialogHandler();
        this.floatingTouchInterface = FloatingTouchController.getInstance(this, (MainActivity) viewListener);
    }

    private boolean checkPermission() {//要求使用者給予允許顯示於螢幕上方權限(顯示游標用)
        boolean premissionStat = true;
        if (!Settings.canDrawOverlays((Context) viewListener)) {
            premissionStat = false;
        }

        if (ContextCompat.checkSelfPermission((Context) viewListener, Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED) {
            premissionStat = false;
        }

        return premissionStat;
    }

    private void requestPermission() {
        Intent intent = new Intent();
        intent.setAction(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
        startActivity((Context) viewListener, intent, null);
        ActivityCompat.requestPermissions((Activity) viewListener, new String[]{Manifest.permission.CAMERA, Manifest.permission.SYSTEM_ALERT_WINDOW}, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && (grantResults[0] == PackageManager.PERMISSION_DENIED)) {
                //Toast.makeText(this, "Camera permission is required for floating touch functionality.", Toast.LENGTH_SHORT).show();
                onDestroy();
            }
        }
    }

    @Override
    public void showRegisterDialog() {
        if (connectionStatus == ConnectionStatus.CONNECTED) {
            RegisterDialog dialog = RegisterDialog.newInstance(registerDialogListener);
            dialog.show(fragmentManager, "registerDialog");
        } else
            viewListener.showToast("目前無法連線至資料庫，請確認相關設定");
    }

    @Override
    public void showSettingsDialog() {
        SettingDialog dialog = SettingDialog.newInstance(settingDialogListener, severIpDialogListener, sensitivityDialogListener);
        dialog.show(fragmentManager, "settingDialog");
    }

    @Override
    public void nextClinicRoom() {
        if (connectionStatus == ConnectionStatus.CONNECTED)
            reloadCurrentClinicRoomData(1);
        else
            viewListener.showToast("目前無法連線至資料庫，請確認相關設定");
    }

    @Override
    public void previousClinicRoom() {
        if (connectionStatus == ConnectionStatus.CONNECTED)
            reloadCurrentClinicRoomData(-1);
        else
            viewListener.showToast("目前無法連線至資料庫，請確認相關設定");
    }

    @Override
    public void onResume() {
        startScheduler();
        floatingTouchInterface.startFloatingTouch();
    }

    @Override
    public void onPause() {
        stopScheduler();
        floatingTouchInterface.stopFloatingTouch();
    }

    @Override
    public void onDestroy() {
        stopScheduler();
    }

    /**
     * 更新現在的診間資訊
     */
    private void updateCurrentClinicRoomInformation() {
        if (currentClinicRoom == null)
            currentClinicRoom = appData.getClinicRoomList().get(0);

        List<RegisterData> registerDatas = appData.getRegisterDatasOfClinicRoom(currentClinicRoom);
        registerDatas.sort(registerDataComparator);

        List<Integer> waitSerialNumbers = new ArrayList<>();
        List<String> waitPatientMaskedNames = new ArrayList<>();
        List<String> waitPatientMaskedHumanIds = new ArrayList<>();

        List<Integer> passSerialNumbers = new ArrayList<>();
        List<String> passPatientMaskedNames = new ArrayList<>();
        List<String> passPatientMaskedHumanIds = new ArrayList<>();

        for (int i = 0; i < registerDatas.size(); i++) {
            RegisterData data = registerDatas.get(i);

            if (data.getStatus().getName().equals("已報到")) {
                waitSerialNumbers.add(i + 1);
                waitPatientMaskedNames.add(data.getPatient().getMaskedName());
                waitPatientMaskedHumanIds.add(data.getPatient().getMaskedHumanId());
            } else if (data.getStatus().getName().equals("已過號")) {
                passSerialNumbers.add(i + 1);
                passPatientMaskedNames.add(data.getPatient().getMaskedName());
                passPatientMaskedHumanIds.add(data.getPatient().getMaskedHumanId());
            }
        }

        int nowNumber = currentClinicRoom.getNowNumber();
        viewListener.runOnMainThread(() -> {
            viewListener.updateClinicRoomInformation(currentClinicRoom.getId(), currentClinicRoom.getName(),
                    currentClinicRoom.getSubject().getName(), appData.getDoctorByClinicRoom(currentClinicRoom).getName());
            viewListener.updateWaitList(waitSerialNumbers, waitPatientMaskedNames, waitPatientMaskedHumanIds);
            viewListener.updatePassList(passSerialNumbers, passPatientMaskedNames, passPatientMaskedHumanIds);

            if (nowNumber > 0)
                viewListener.updateCurrentPatientData(nowNumber, registerDatas.get(nowNumber - 1).getPatient().getMaskedName());
            else
                viewListener.updateCurrentPatientData(-1, null);
        });

    }

    /**
     * 排程器啟動
     */
    public void startScheduler() {
        scheduler = new Timer();
        scheduler.schedule(new TimerTask() {
            @Override
            public void run() {
                schedulerTick();
            }
        }, 0, API_REFRESH_INTERVAL);
    }

    /**
     * 排程器執行一次
     */
    private void tickOnce() {
        scheduler.schedule(new TimerTask() {
            @Override
            public void run() {
                schedulerTick();
            }
        }, 0);
    }

    /**
     * 排程器停止
     */
    public void stopScheduler() {
        if (scheduler != null) {
            scheduler.cancel();
            scheduler.purge();
            scheduler = null;
            isRefreshing = false;
        }
    }

    /**
     * 重新載入現在診間的資料
     *
     * @param offset 偏移(決定是否切換為前後一間)
     */
    private void reloadCurrentClinicRoomData(int offset) {
        try {
            isRefreshing = true;
            connectionStatus = ConnectionStatus.CONNECTING;

            viewListener.runOnMainThread(() -> viewListener.updateConnectionStatus(connectionStatus));

            ActionResponse clinicRoomListResponse = appData.reloadClinicRoomList();

            if (!clinicRoomListResponse.isSuccess()) {
                connectionStatus = ConnectionStatus.DISCONNECTED;

                viewListener.runOnMainThread(() -> {
                    viewListener.updateConnectionStatus(connectionStatus);
                    viewListener.showToast("連線失敗, " + clinicRoomListResponse.getMessage());
                });

                isRefreshing = false;
                return;
            }

            List<ClinicRoom> clinicRooms = appData.getClinicRoomList();
            int index = -1;
            boolean allClinicRoomIsDisable = true;

            for (int i = 0; i < clinicRooms.size(); i++) {
                ClinicRoom room = clinicRooms.get(i);
                if (room.isActive())
                    allClinicRoomIsDisable = false;
                if (currentClinicRoom.getId() == room.getId())
                    index = i;
            }

            if (allClinicRoomIsDisable) {
                connectionStatus = ConnectionStatus.CONNECTING;
                viewListener.runOnMainThread(() -> viewListener.updateConnectionStatus(connectionStatus));
                throw new Exception("All clinic rooms are disabled");
            }

            switch (offset) {
                case 0:
                    if (index == -1 || !clinicRooms.get(index).isActive()) {
                        viewListener.runOnMainThread(() -> {
                            viewListener.showToast("原診間被禁用或移除，重新載入診間列表");
                        });

                        do
                            index++;
                        while (index < clinicRooms.size() && !clinicRooms.get(index).isActive());
                    }

                    break;
                case 1:
                    if (index == -1)
                        viewListener.runOnMainThread(() -> {
                            viewListener.showToast("原診間被禁用或移除，重新載入診間列表");
                        });

                    do {
                        index++;

                        if (index == clinicRooms.size())
                            index = 0;
                    }
                    while (!clinicRooms.get(index).isActive());

                    break;
                case -1:
                    if (index == -1) {
                        viewListener.runOnMainThread(() -> {
                            viewListener.showToast("原診間被禁用或移除，重新載入診間列表");
                        });
                        index = clinicRooms.size();
                    }

                    do {
                        index--;

                        if (index < 0)
                            index = clinicRooms.size() - 1;
                    }
                    while (!clinicRooms.get(index).isActive());

                    break;
                default:
                    throw new Exception("Invalid offset");
            }

            currentClinicRoom = clinicRooms.get(index);

            ActionResponse currentClinicRoomDataResponse = appData.reloadClinicRoomData(currentClinicRoom);

            if (currentClinicRoomDataResponse.isSuccess()) {
                updateCurrentClinicRoomInformation();

                connectionStatus = ConnectionStatus.CONNECTED;
                viewListener.runOnMainThread(() -> {
                    viewListener.updateConnectionStatus(connectionStatus);
                });

            } else {
                connectionStatus = ConnectionStatus.DISCONNECTED;

                viewListener.runOnMainThread(() -> {
                    viewListener.updateConnectionStatus(connectionStatus);
                    viewListener.showToast("連線失敗, " + currentClinicRoomDataResponse.getMessage());
                });
            }
        } catch (Throwable t) {
            Log.e("ReloadClinicRoomData", "MainPresenter: 排程任務發生致命錯誤! " + t.getMessage());
            viewListener.runOnMainThread(() -> {
                viewListener.showToast(t.getMessage());
            });
        } finally {
            isRefreshing = false;

            if (connectionStatus == ConnectionStatus.CONNECTING) {
                connectionStatus = ConnectionStatus.DISCONNECTED;

                viewListener.runOnMainThread(() -> {
                    viewListener.updateConnectionStatus(connectionStatus);
                });
            }
        }
    }


    /**
     * 重新載入資料庫
     */
    private void reloadDataBase() {
        try {
            isRefreshing = true;
            connectionStatus = ConnectionStatus.CONNECTING;
            viewListener.runOnMainThread(() -> viewListener.updateConnectionStatus(connectionStatus));

            ActionResponse response = appData.reloadDataBase();

            if (response.isSuccess()) {
                updateCurrentClinicRoomInformation();
                connectionStatus = ConnectionStatus.CONNECTED;

                viewListener.runOnMainThread(() -> {
                    viewListener.updateConnectionStatus(connectionStatus);
                });

                initialDataLoaded = true;
            } else {
                connectionStatus = ConnectionStatus.DISCONNECTED;

                viewListener.runOnMainThread(() -> {
                    viewListener.updateConnectionStatus(connectionStatus);
                    viewListener.showToast("連線失敗, " + response.getMessage());
                    Log.d("webapi", "reloadDataBase: " + response.getMessage());
                });
            }
        } catch (Throwable t) {
            Log.e("ReloadAllData", "MainPresenter: 排程任務發生致命錯誤! " + t.getMessage());

            viewListener.runOnMainThread(() -> {
                viewListener.showToast(t.getMessage());
            });
        } finally {
            isRefreshing = false;

            if (connectionStatus == ConnectionStatus.CONNECTING) {
                connectionStatus = ConnectionStatus.DISCONNECTED;

                viewListener.runOnMainThread(() -> {
                    viewListener.updateConnectionStatus(connectionStatus);
                });
            }
        }
    }

    /**
     * 排程器每次執行的方法
     */
    private void schedulerTick() {
        if (initialDataLoaded && cycleCount < 3) {
            reloadCurrentClinicRoomData(0);
            cycleCount++;

        } else {
            reloadDataBase();
            cycleCount = 0;
        }
    }

    /**
     * 處理SettingDialog的事件邏輯
     */
    class SettingDialogHandler implements SettingDialogListener {
        @Override
        public void showIpSettingDialog(ServerIpDialogListener severIpDialogListener) {
            ServerIpDialog dialog = ServerIpDialog.newInstance(severIpDialogListener);
            dialog.show(fragmentManager, "ServerIpDialog");
        }

        @Override
        public void showOperationSensitivitySettingDialog(SensitivityDialogListener sensitivityDialogListener) {
            SensitivityDialog dialog = SensitivityDialog.newInstance(appData.getOperationSensitivity(), sensitivityDialogListener);
            dialog.show(fragmentManager, "SensitivityDialog");
        }
    }

    /**
     * 處理ServerIpDialog的事件邏輯
     */
    class ServerIpDialogHandler implements ServerIpDialogListener {
        @Override
        public void setServerIp(String ip, int port) {
            ActionResponse ipResponse = appData.setSeverIp(ip);
            ActionResponse portResponse = appData.setSeverPort(port);

            if (ipResponse.isSuccess() && portResponse.isSuccess()) {
                viewListener.showToast("設定成功");
                tickOnce();
            } else if (!ipResponse.isSuccess())
                viewListener.showToast("設定失敗, " + ipResponse.getMessage());
            else
                viewListener.showToast("設定失敗, " + portResponse.getMessage());
        }

        @Override
        public String getServerIp() {
            return appData.getSeverIp();
        }

        @Override
        public int getServerPort() {
            return appData.getSeverPort();
        }
    }

    /**
     * 處理SensitivityDialog的事件邏輯
     */
    class SensitivityDialogHandler implements SensitivityDialogListener {
        @Override
        public void cancelOriginalSensitivity(int originalSensitivity) {
            appData.setOperationSensitivity(originalSensitivity);
        }

        @Override
        public void increaseOperationSensitivity(int amount) {
            appData.increaseOperationSensitivity(amount);
            floatingTouchInterface.setSensitivity(appData.getOperationSensitivity() / 10.0f);
        }

        @Override
        public void decreaseOperationSensitivity(int amount) {
            appData.decreaseOperationSensitivity(amount);
            floatingTouchInterface.setSensitivity(appData.getOperationSensitivity() / 10.0f);
        }

        @Override
        public int getOperationSensitivity() {
            return appData.getOperationSensitivity();
        }
    }

    /**
     * 處理RegisterDialog的事件邏輯
     */
    class RegisterDialogHandler implements RegisterDialogListener {
        @Override
        public void onRegister(String patientHumanId) {
            ActionResponse response = appData.register(patientHumanId, currentClinicRoom);

            if (response.isSuccess())
                viewListener.showToast("報到成功");
            else {
                viewListener.showToast("報到失敗, " + response.getMessage());
                Log.e("webapi", "onRegister: " + response.getMessage());
            }

            updateCurrentClinicRoomInformation();
        }

        @Override
        public void onStartScanning() {
            if (floatingTouchInterface != null)
                floatingTouchInterface.stopFloatingTouch();
        }

        @Override
        public void onStopScanning() {
            if (floatingTouchInterface != null)
                if (floatingTouchInterface.isFloatingTouchActive())
                    floatingTouchInterface.stopFloatingTouch();

            floatingTouchInterface.startFloatingTouch();
        }
    }
}
