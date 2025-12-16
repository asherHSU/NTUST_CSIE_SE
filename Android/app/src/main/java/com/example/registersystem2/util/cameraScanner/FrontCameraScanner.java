package com.example.registersystem2.util.cameraScanner;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.Image;
import android.util.Log;
import android.util.Size;

import androidx.annotation.NonNull;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.core.resolutionselector.ResolutionSelector;
import androidx.camera.core.resolutionselector.ResolutionStrategy;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * IdCardScanner的具體實現，使用前鏡頭
 */
public final class FrontCameraScanner implements IdCardScanner {

    private final Context context;
    private final LifecycleOwner lifecycleOwner;
    private final PreviewView previewView;
    private ExecutorService cameraExecutor;
    private ProcessCameraProvider cameraProvider;

    private final ScannerCallBack currentCallback;

    public FrontCameraScanner(Context context, LifecycleOwner owner, ScannerCallBack currentCallback, PreviewView previewView) {
        this.context = context;
        this.lifecycleOwner = owner;
        this.currentCallback = currentCallback;
        this.previewView = previewView;
    }

    private void analyzeImage(@NonNull ImageProxy imageProxy) {
        Log.d("CameraCheck", "正在分析一張影像... 時間: " + System.currentTimeMillis());

        @SuppressLint("UnsafeOptInUsageError")
        Image mediaImage = imageProxy.getImage();

        if (mediaImage != null) {
            InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());

            BarcodeScannerOptions options = new BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build();
            BarcodeScanner scanner = BarcodeScanning.getClient(options);
            scanner.process(image).addOnSuccessListener(barcodes -> {
                for (Barcode barcode : barcodes)
                    if (currentCallback != null)
                        currentCallback.onScanSuccess(barcode.getRawValue());

            }).addOnFailureListener(e -> {
                if (currentCallback != null)
                    currentCallback.onScanFailure(e.getMessage());
            }).addOnCompleteListener(task -> imageProxy.close());

        } else
            imageProxy.close();
    }

    @Override
    public void startScan() {
        if (cameraExecutor == null || cameraExecutor.isShutdown())
            cameraExecutor = Executors.newSingleThreadExecutor();

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(context);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ResolutionSelector resolutionSelector = new ResolutionSelector.Builder()
                        .setResolutionStrategy(new ResolutionStrategy(new Size(1920, 1080), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER)).build();

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setResolutionSelector(resolutionSelector)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(cameraExecutor, this::analyzeImage);

                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;
                cameraProvider.unbindAll();

                // 取得 Camera 實例以便設定 zoom
                androidx.camera.core.Camera camera = cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, imageAnalysis, preview);

                // 在 UI thread 設定放大（2x），並處理例外
                previewView.post(() -> {
                    try {
                        // 若裝置不支援 2x，API 會拋出例外或失敗，這裡以 listener 處理結果
                        com.google.common.util.concurrent.ListenableFuture<Void> f = camera.getCameraControl().setZoomRatio(2f);
                        f.addListener(() -> {
                            Log.d("FrontCameraScanner", "Zoom set to 2x");
                        }, ContextCompat.getMainExecutor(context));
                    } catch (Exception e) {
                        Log.w("FrontCameraScanner", "設定 zoom 失敗: " + e.getMessage(), e);
                    }
                });

            } catch (Exception e) {
                currentCallback.onScanFailure(e.getMessage());
            }
        }, ContextCompat.getMainExecutor(context));
    }

    @Override
    public void stopScan() {
        if (cameraProvider != null)
            cameraProvider.unbindAll();
        if (cameraExecutor != null)
            cameraExecutor.shutdown();
    }
}
