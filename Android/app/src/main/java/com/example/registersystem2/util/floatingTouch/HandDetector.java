package com.example.registersystem2.util.floatingTouch;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.Image;
import android.util.Log;
import androidx.camera.core.ImageProxy;

import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.core.Delegate;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult;
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark;

import java.util.List;

public class HandDetector {
    private static final String TAG = "HandDetector"; //log
    //private static volatile HandDetector instance; //移除單例模式
    private HandLandmarker handLandmarker;
    private final Context context;
    private YuvToRgbConverter yuvToRgbConverter;
    private final int[] handNode = {0, 4, 8, 3, 5, 9, 13, 17};
    private volatile HandPoints LeastHandPoint;

    //移除單例模式 建構子改為公開 
    public HandDetector(Context context) {
        // init some data that ues transfer data
        this.context = context.getApplicationContext();
        this.yuvToRgbConverter = new YuvToRgbConverter(this.context);
        LeastHandPoint = new HandPoints();
    }

    private void returnLivestreamResult(HandLandmarkerResult result, MPImage inputImage) {
        // 檢查 `result.landmarks()` 是否為空，為空表示沒有偵測到手
        if (result.landmarks().isEmpty()) {
            LeastHandPoint.resetAll();
            return;
        }

        // `result.landmarks()` 是一個 List<List<NormalizedLandmark>>
        // 外層 List 對應偵測到的手 (因為我們設定了 numHands=1，所以 size 最多為 1)
        // 內層 List 包含了一隻手的所有 21 個關節點
        List<NormalizedLandmark> landmarks = result.landmarks().get(0);

        // 遍歷我們自訂的 `handNode` 陣列
        for (int i = 0; i < LeastHandPoint.getSize(); i++) {
            // 安全性檢查，確保索引沒有越界
            if (i < landmarks.size()) {
                // 從 MediaPipe 的 21 個點中，獲取我們感興趣的那個點
                NormalizedLandmark landmark = landmarks.get(i);

                // 將獲取到的正規化座標 (0.0 - 1.0) 更新到我們的 `LeastHandPoint` 陣列中
                LeastHandPoint.setPoint(i, landmark.x(), landmark.y());
            }
        }
        //Log.d(TAG, "Hand landmarks detected. Wrist X: " + LeastHandPoint[0].x + " Y:" + LeastHandPoint[0].y);
    }

    private void returnLivestreamError(Exception error) {
        Log.e(TAG, "MediaPipe Error: " + error.getMessage());
    }

    public void startDetection() {
        //init build
        BaseOptions baseOptions = BaseOptions.builder()
                .setModelAssetPath("model/hand_landmarker.task")
                .setDelegate(Delegate.GPU)
                .build();

        // 設定 HandLandmarker 的具體選項
        HandLandmarker.HandLandmarkerOptions options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setNumHands(1) // 只偵測一隻手
                .setMinHandDetectionConfidence(0.3f) // 最小偵測信賴度
                .setMinTrackingConfidence(0.3f) // 最小追蹤信賴度
                .setMinHandPresenceConfidence(0.3f) // 最小存在信賴度
                .setRunningMode(RunningMode.LIVE_STREAM) // 設定為直播模式
                .setResultListener(this::returnLivestreamResult)
                .setErrorListener(this::returnLivestreamError)
                .build();

        // 建立 HandLandmarker 實例
        handLandmarker = HandLandmarker.createFromOptions(context, options);
    }

    public void sendImage(ImageProxy imageProxy) {
        if (handLandmarker == null) {
            Log.e(TAG, "HandLandmarker is not initialized.");
            if (imageProxy != null) imageProxy.close();
            return;
        }

        if (imageProxy == null) {
            return;
        }

        @SuppressWarnings("UnsafeOptInUsageError")
        Image image = imageProxy.getImage();
        if (image == null) {
            imageProxy.close();
            return;
        }

        try {
            // 1. 將 YUV 格式的 Image 轉換為 Bitmap
            Bitmap bitmapBuffer = Bitmap.createBitmap(image.getWidth(), image.getHeight(), Bitmap.Config.ARGB_8888);
            yuvToRgbConverter.yuvToRgb(image, bitmapBuffer);

            // 2. 從 ImageProxy 獲取旋轉角度
            int rotation = imageProxy.getImageInfo().getRotationDegrees();

            // 3. 建立 Matrix 來旋轉 Bitmap，使其方向與設備方向一致
            Matrix matrix = new Matrix();
            matrix.postRotate(rotation);
            Bitmap rotatedBitmap = Bitmap.createBitmap(
                    bitmapBuffer, 0, 0, bitmapBuffer.getWidth(), bitmapBuffer.getHeight(), matrix, true
            );


            // 4. 將旋轉後的 Bitmap 轉換為 MediaPipe 的 MPImage 格式
            MPImage mpImage = new BitmapImageBuilder(rotatedBitmap).build();

            // 5. 使用系統時間作為時間戳，進行非同步偵測
            long frameTime = System.nanoTime();
            handLandmarker.detectAsync(mpImage, frameTime);
        } catch (Exception e) {
            Log.e(TAG, "startDetection error: " + e.getMessage());
        } finally {
            // 確保 ImageProxy 在所有情況下都被關閉，避免 maxImages 已被佔滿的 IllegalStateException
            imageProxy.close();
        }
    }

    public HandPoints getLeastHandPoint() {
        return this.LeastHandPoint;
    }

    public void stopDetection() {
        if (handLandmarker != null) {
            handLandmarker.close();
            handLandmarker = null; // 設為 null 以便垃圾回收
            Log.d(TAG, "HandLandmarker closed.");
        }
    }

    public boolean isReady() {
        return handLandmarker != null;
    }
}
