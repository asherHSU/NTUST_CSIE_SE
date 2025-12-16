package com.example.registersystem2.form.main;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.registersystem2.R;
import com.example.registersystem2.data.AppDataSource;
import com.example.registersystem2.data.DataRepository;
import com.example.registersystem2.data.databaseModel.DatabaseEntity;
import com.example.registersystem2.data.web.HttpService;
import com.example.registersystem2.data.web.LocalTestingData;
import com.example.registersystem2.data.RuntimeDataStorage;

import java.util.List;

import android.os.Handler; // <-- 匯入 Handler
import android.os.Looper; // <-- 匯入 Looper

/**
 * 主程式進入點與主畫面
 */
public final class MainActivity extends AppCompatActivity implements MainViewListener {

    private boolean isInitialUIUpdated = false;
    private boolean isShowFloatingTouchPreview = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private MainActionListener actionListener;
    private Button btn_register, btn_testFloatingTouch;
    private FrameLayout frameFloatingTouchPreview;;
    private ImageView img_settings, img_nextClinicRoom, img_previousClinicRoom, img_connectionStatus;
    private TextView txt_currentClinicRoomNumber,txt_currentClinicRoomName, txt_currentClinicRoomDepartment, txt_currentDoctorName, txt_currentPatientNumber, txt_currentPatientName;
    private LinearLayout lin_waitList, lin_passList;

    /**
     * 初始化Presenter
     */
    private void initPresenter() {
        DataRepository appDataSource = new AppDataSource(RuntimeDataStorage.newInstance(), DatabaseEntity.newInstance(), new HttpService());
        actionListener = new MainPresenter(this, appDataSource, getSupportFragmentManager());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registered_check);
        initPresenter();
        img_nextClinicRoom = findViewById(R.id.img_nextClinicRoom);
        img_previousClinicRoom = findViewById(R.id.img_previousClinicRoom);
        img_settings = findViewById(R.id.img_settings);
        img_connectionStatus = findViewById(R.id.img_connectionStatus);
        lin_waitList = findViewById(R.id.lin_waitList);
        lin_passList = findViewById(R.id.lin_passList);
        btn_register = findViewById(R.id.btn_register);
        txt_currentClinicRoomNumber = findViewById(R.id.txt_clinicRoomNumber);
        btn_testFloatingTouch = findViewById(R.id.btn_testFloatingTouch);
        txt_currentClinicRoomName = findViewById(R.id.txt_clinicRoomName);
        txt_currentClinicRoomDepartment = findViewById(R.id.txt_clinicRoomDepartment);
        txt_currentDoctorName = findViewById(R.id.txt_doctorName);
        txt_currentPatientNumber = findViewById(R.id.txt_nowNumber);
        txt_currentPatientName = findViewById(R.id.txt_patientName);
        frameFloatingTouchPreview = findViewById(R.id.frame_floatingTouchPreview);
        img_nextClinicRoom.setOnClickListener(view -> onNextClinicRoomClicked());
        img_previousClinicRoom.setOnClickListener(view -> onPreviousClinicRoomClicked());
        img_settings.setOnClickListener(view -> onSettingsClicked());
        btn_register.setOnClickListener(view -> onRegisterClicked());
        btn_testFloatingTouch.setOnClickListener(view -> onTestFloatingTouchClicked());
    }

    @Override
    protected void onResume() {
        super.onResume();
        actionListener.onResume();
        isInitialUIUpdated = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        actionListener.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        actionListener.onDestroy();
    }


    /**
     * 建立病患名單LinearLayout的LayoutParams
     * @return 設定好的LayoutParams
     */
    private LinearLayout.LayoutParams createPatientLayoutParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(5, 5, 5, 5);
        return params;
    }

    /**
     * 建立框架LinearLayout的LayoutParams
     * @param weight 權重
     * @return 設定好的LayoutParams
     */
    private LinearLayout.LayoutParams createHorizontalWeightedParams(float weight) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
    }

    private void onRegisterClicked() {
        actionListener.showRegisterDialog();
    }

    private void onSettingsClicked() {
        actionListener.showSettingsDialog();
    }

    private void onNextClinicRoomClicked() {
        actionListener.nextClinicRoom();
    }

    private void onPreviousClinicRoomClicked() {
        actionListener.previousClinicRoom();
    }

    private void onTestFloatingTouchClicked() {
        ViewGroup.LayoutParams params = frameFloatingTouchPreview.getLayoutParams();
        if (params == null) {
            params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        if (isShowFloatingTouchPreview) {
            btn_testFloatingTouch.setText("show camera");
            isShowFloatingTouchPreview = false;
            // 隱藏或還原為 1dp（原設定）
            params.width = 1;
            params.height = 1;
            frameFloatingTouchPreview.setLayoutParams(params);
        } else {
            btn_testFloatingTouch.setText("hide camera");
            isShowFloatingTouchPreview = true;
            // 設定為 640dp x 720dp 並顯示
            params.width = 720;
            params.height = 960;
            frameFloatingTouchPreview.setLayoutParams(params);
        }
    }

    @Override
    public void updateConnectionStatus(ConnectionStatus status) {
        if (!isInitialUIUpdated)
            return;

        switch (status) {
            case DISCONNECTED:
                img_connectionStatus.setImageResource(R.drawable.cloud_off_30dp);
                txt_currentClinicRoomNumber.setText("--");
                txt_currentClinicRoomName.setText("--");
                txt_currentClinicRoomDepartment.setText("--");
                txt_currentDoctorName.setText("--");
                txt_currentPatientNumber.setText("--");
                txt_currentPatientName.setText("--");
                lin_waitList.removeAllViews();
                lin_passList.removeAllViews();
                break;
            case CONNECTED:
                img_connectionStatus.setImageResource(R.drawable.cloud_done_30dp);
                break;
            case CONNECTING:
                img_connectionStatus.setImageResource(R.drawable.cloud_sync_30dp);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + status);
        }
    }

    @Override
    public void updateWaitList(List<Integer> serialNumbers, List<String> patientMaskedNames, List<String> patientMaskedHumanIds) {
        if (!isInitialUIUpdated)
            return;

        lin_waitList.removeAllViews();

        for(int i=0;i<serialNumbers.size();i++){
            LinearLayout dataLayout = new LinearLayout(this);
            dataLayout.setOrientation(LinearLayout.HORIZONTAL);
            dataLayout.setGravity(Gravity.CENTER);
            dataLayout.setLayoutParams(createPatientLayoutParams());

            TextView txt_number = new TextView(this);
            txt_number.setText(String.valueOf(serialNumbers.get(i)));
            txt_number.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            txt_number.setLayoutParams(createHorizontalWeightedParams(1.0f));
            dataLayout.addView(txt_number);

            TextView txt_name = new TextView(this);
            txt_name.setText(patientMaskedNames.get(i));
            txt_name.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            txt_name.setLayoutParams(createHorizontalWeightedParams(1.0f));
            dataLayout.addView(txt_name);

            TextView txt_id = new TextView(this);
            txt_id.setText(patientMaskedHumanIds.get(i));
            txt_id.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            txt_id.setLayoutParams(createHorizontalWeightedParams(2.0f));
            dataLayout.addView(txt_id);

            lin_waitList.addView(dataLayout);
        }
    }

    @Override
    public void updatePassList(List<Integer> serialNumbers, List<String> patientMaskedNames, List<String> patientMaskedHumanIds) {
        if (!isInitialUIUpdated)
            return;

        lin_passList.removeAllViews();

        for(int i=0;i<serialNumbers.size();i++){
            LinearLayout dataLayout = new LinearLayout(this);
            dataLayout.setOrientation(LinearLayout.HORIZONTAL);
            dataLayout.setGravity(Gravity.CENTER);
            dataLayout.setLayoutParams(createPatientLayoutParams());

            TextView txt_number = new TextView(this);
            txt_number.setText(String.valueOf(serialNumbers.get(i)));
            txt_number.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            txt_number.setLayoutParams(createHorizontalWeightedParams(1.0f));
            dataLayout.addView(txt_number);

            TextView txt_name = new TextView(this);
            txt_name.setText(patientMaskedNames.get(i));
            txt_name.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            txt_name.setLayoutParams(createHorizontalWeightedParams(1.0f));
            dataLayout.addView(txt_name);

            TextView txt_id = new TextView(this);
            txt_id.setText(patientMaskedHumanIds.get(i));
            txt_id.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            txt_id.setLayoutParams(createHorizontalWeightedParams(2.0f));
            dataLayout.addView(txt_id);

            lin_passList.addView(dataLayout);
        }
    }

    @Override
    public void updateClinicRoomInformation(int clinicRoomNumber,String clinicRoomName , String subject, String doctorName) {
        if (!isInitialUIUpdated)
            return;

        txt_currentClinicRoomNumber.setText(String.valueOf(clinicRoomNumber));
        txt_currentClinicRoomName.setText(clinicRoomName);
        txt_currentClinicRoomDepartment.setText(subject);
        txt_currentDoctorName.setText(doctorName);
    }

    @Override
    public void updateCurrentPatientData(int patientNumber, String patientName) {
        if (!isInitialUIUpdated)
            return;
        if(patientNumber == -1){
            txt_currentPatientNumber.setText("--");
            txt_currentPatientName.setText("--");
        }
        else {
            txt_currentPatientNumber.setText(String.valueOf(patientNumber));
            txt_currentPatientName.setText(patientName);
        }
    }


    @Override
    public void showToast(String msg) {
        if (!isInitialUIUpdated)
            return;

        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void runOnMainThread(Runnable action) {
        mainHandler.post(action);
    }
}