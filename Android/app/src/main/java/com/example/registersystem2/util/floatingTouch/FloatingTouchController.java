package com.example.registersystem2.util.floatingTouch;

import android.util.Log;
import android.util.Size;
import androidx.camera.core.CameraProvider;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.core.resolutionselector.ResolutionSelector;
import androidx.camera.core.resolutionselector.ResolutionStrategy;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import com.example.registersystem2.form.main.MainActionListener;
import com.example.registersystem2.form.main.MainActivity;
import com.example.registersystem2.R;
import com.example.registersystem2.form.main.MainPresenter;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.*;

public class FloatingTouchController implements IFloatingTouch {
    private static volatile FloatingTouchController instance;
    private MainActivity mainActivity;
    private MainPresenter mainPresenter;
    private HandDetector handDetector;
    private ExecutorService cameraExecutor;
    private ProcessCameraProvider cameraProvider;
    private PreviewView previewView;
    private CameraPreviewRender cameraPreviewRender;
    private ScheduledExecutorService handPointPoller;
    private ScheduledFuture<?> handPointPollerFuture;
    private CursorIndicator cursorIndicator;
    private GestureDetector gestureDetector;
    private TouchDispatcher touchDispatcher;
    private boolean isFloatingTouchActive = false;

    private FloatingTouchController(MainPresenter mainPresenter, MainActivity activity) {
        // Constructor implementation
        this.mainActivity = activity;
        this.mainPresenter = mainPresenter;
        previewView = activity.findViewById(R.id.previewView_floatingTouch);
        cameraExecutor = Executors.newSingleThreadExecutor();               // <- new activity in function
        cameraPreviewRender = activity.findViewById(R.id.cameraPreviewRender); // <- connect to CameraPreviewRender
        cursorIndicator = new CursorIndicator(activity);
        touchDispatcher = new TouchDispatcher(mainPresenter, activity);
        gestureDetector = new GestureDetector(activity, (GestureType type) -> {
            int x = (int) cursorIndicator.getShowingX();
            int y = (int) cursorIndicator.getShowingY();

            if (type == GestureType.CLICK) {
                touchDispatcher.dispatchClickGesture(x, y);
            } else if (type == GestureType.DRAG) {
                touchDispatcher.dispatchDragGesture(x, y);
            }else if(type == GestureType.START_DRAG){
                touchDispatcher.startDragGesture(x, y);
            } else if (type == GestureType.STOP_DRAG) {
                touchDispatcher.endDragGesture(x, y);
            } else if (type == GestureType.FLIP) {
                touchDispatcher.dispatchFlipGesture();
            } else if (type == GestureType.LEFT_SLIDE) {
                touchDispatcher.dispatchRightSlide();
            } else if (type == GestureType.RIGHT_SLIDE) {
                touchDispatcher.dispatchLeftSlide();
            }
        });
    }

    public static FloatingTouchController getInstance(MainPresenter mainPresenter,MainActivity activity) {
        if (instance == null) {
            synchronized (FloatingTouchController.class) {
                if (instance == null) {
                    instance = new FloatingTouchController(mainPresenter,activity);
                }
            }
        }
        return instance;
    }

    public void startFloatingTouch() {
        if (!isFloatingTouchActive) {
            isFloatingTouchActive = true;
            startCamera();
        }

        if (cursorIndicator == null) {
            cursorIndicator = new CursorIndicator(mainActivity);
        }

        cursorIndicator.setCursorActive(true);
        gestureDetector.startDetecting();
        startScheduler();
    }

    private void startScheduler() {
        // 啟動每 30ms 呼叫 getLeastHandPoint 的 poller
        if (handPointPoller == null || handPointPoller.isShutdown()) {
            handPointPoller = Executors.newSingleThreadScheduledExecutor();
            handPointPollerFuture = handPointPoller.scheduleWithFixedDelay(() -> {
                try {
                    if (handDetector != null && handDetector.isReady()) {

                        HandPoints points = handDetector.getLeastHandPoint();
                        //Log.d("FloatingTouchController", "Polled least hand point, len=" + (points == null ? 0 : points.getSize()));

                        // update UI on main thread to avoid WindowManager/View threading issues
                        try {
                            mainActivity.runOnUiThread(() -> cursorIndicator.updateCursorPosition(points));
                        } catch (Exception e) {
                            Log.e("FloatingTouchController", "Failed to post cursor update to UI thread", e);
                        }

                        gestureDetector.addHandPoints(points);
                    } else {
                        Log.w("FloatingTouchController", "handDetector not ready (poll)");
                    }
                } catch (Exception e) {
                    Log.e("FloatingTouchController", "Hand point poll error: ", e);
                }
                //delay 16 -> 60fps
                //delay 33 -> 30fps
            }, 0, 16, TimeUnit.MILLISECONDS);
        }
    }

    private void startCamera() {
        // 重新初始化 HandDetector
        if (handDetector == null || !handDetector.isReady()) {
            handDetector = new HandDetector(mainActivity);
            if (cameraPreviewRender != null) {
                cameraPreviewRender.setHandDetector(handDetector);
            }
            handDetector.startDetection();
        }

        // 優雅關閉舊的 executor，避免 race condition
        try {
            if (cameraExecutor != null && !cameraExecutor.isShutdown()) {
                cameraExecutor.shutdown();
                try {
                    cameraExecutor.awaitTermination(200, TimeUnit.MILLISECONDS);
                } catch (InterruptedException ignored) { }
            }
        } catch (Exception e) {
            Log.w("FloatingTouchController", "Error shutting down old cameraExecutor", e);
        }
        cameraExecutor = Executors.newSingleThreadExecutor();

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(mainActivity);
        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                if (cameraProvider == null) {
                    Log.e("FloatingTouchController", "CameraProvider is null!");
                    isFloatingTouchActive = false;
                    return;
                }

                // 確保 previewView 已附著於視圖樹，才設定 SurfaceProvider 並 bind，相機綁定必須在 UI thread 執行
                previewView.post(() -> {
                    try {
                        if (previewView.getSurfaceProvider() == null) {
                            Log.w("FloatingTouchController", "PreviewView SurfaceProvider is null, abort bind");
                            return;
                        }

                        Preview preview = new Preview.Builder().build();
                        preview.setSurfaceProvider(previewView.getSurfaceProvider());

                        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build();

                        imageAnalysis.setAnalyzer(cameraExecutor, image -> {
                            try {
                                if (handDetector != null && handDetector.isReady()) {
                                    handDetector.sendImage(image);
                                } else {
                                    Log.w("FloatingTouchController", "handDetector not ready, skipping frame");
                                }
                            } catch (Exception e) {
                                Log.e("FloatingTouchController", "Analyzer error: ", e);
                            } finally {
                                image.close();
                            }
                        });

                        // 先解除所有綁定，再綁定新的 lifecycle
                        cameraProvider.unbindAll();
                        cameraProvider.bindToLifecycle(mainActivity, CameraSelector.DEFAULT_FRONT_CAMERA, preview, imageAnalysis);
                        Log.d("FloatingTouchController", "Camera successfully started.");
                    } catch (Exception e) {
                        Log.e("FloatingTouchController", "Camera bind failed in previewView.post: " + e.getMessage(), e);
                        isFloatingTouchActive = false;
                    }
                });
            } catch (Exception e) {
                Log.e("FloatingTouchController", "Camera initialization failed: " + e.getMessage(), e);
                isFloatingTouchActive = false;
            }
        }, ContextCompat.getMainExecutor(mainActivity));
    }

    public void stopFloatingTouch() {
        gestureDetector.stopDetecting();
        cursorIndicator.setCursorActive(false);
        handDetector.stopDetection();
        stopCamera();
        isFloatingTouchActive = false;

        // 停止並清除 handPointPoller
        try {
            if (handPointPollerFuture != null) {
                handPointPollerFuture.cancel(true);
                handPointPollerFuture = null;
            }
            if (handPointPoller != null) {
                handPointPoller.shutdownNow();
                handPointPoller = null;
                Log.d("FloatingTouchController", "Hand point poller stopped.");
            }
        } catch (Exception e) {
            Log.e("FloatingTouchController", "Error stopping hand point poller: ", e);
        }
    }

    private void stopCamera() {
        if(cameraProvider != null){
            cameraProvider.unbindAll();
            Log.d("FloatingTouchController", "Camera unbound from lifecycle.");
        }
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
            Log.d("FloatingTouchController", "Camera stopped for floating touch.");
        }
    }

    public void setSensitivity(float sensitivity) {
        cursorIndicator.setOffsetScale(sensitivity, sensitivity);
    }

    public boolean isFloatingTouchActive() {
        return isFloatingTouchActive;
    }
}