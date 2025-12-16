package com.example.registersystem2.util.floatingTouch;

import android.util.Log;
import android.widget.Toast;
import com.example.registersystem2.form.main.MainActivity;
import com.example.registersystem2.util.floatingTouch.GestureHandler.GestureEngine;

import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class GestureDetector {
    private MainActivity mainActivity;
    private ArrayList<HandPoints> handPointsBuffer;
    private ScheduledExecutorService gestureDetectPoller;
    private ScheduledFuture<?> gestureDetectPollerFuture;
    private volatile boolean isHandPointsBufferUpdated = false;
    private final String TAG = "GestureDetector";
    private GestureType currentGesture = GestureType.NONE;
    private long lastFlipTimestamp = 0, lastGestureTimestamp = 0;
    private final GestureEngine engine = new GestureEngine();
    private final int FLIP_COOLDOWN_MS = 3000, GESTURE_COOLDOWN_MS = 300;
    private GestureChangeListener gestureChangeListener;
    private boolean isDragging = false;

    public GestureDetector(MainActivity context, GestureChangeListener gestureChangeListener) {
        this.mainActivity = context;
        this.handPointsBuffer = new ArrayList<>();
        this.gestureChangeListener = gestureChangeListener;
    }

    public synchronized void addHandPoints(HandPoints handPoints) {
        if (handPoints == null) return;

        //check point validity
        boolean allZero = true;
        for (HandPointData point : handPoints.getAllPoints()) {
            if (point == null || point.getX() < 0 || point.getY() < 0) {
                return;
            }

            if (point.getX() != 0 || point.getY() != 0) {
                allZero = false;
            }
        }

        //hand disappeared, clear buffer
        if (allZero) {
            handPointsBuffer.clear();
            isHandPointsBufferUpdated = false;
            return;
        }

        //if every points diff < 0.01 from last added, ignore
        if (!handPointsBuffer.isEmpty()) {
            HandPoints lastPoints = handPointsBuffer.get(handPointsBuffer.size() - 1);
            boolean isSimilar = true;
            for (int i = 0; i < handPoints.getSize(); i++) {
                HandPointData currentPoint = handPoints.getPoint(i);
                HandPointData lastPoint = lastPoints.getPoint(i);
                if (Math.abs(currentPoint.getX() - lastPoint.getX()) >= 0.01 || Math.abs(currentPoint.getY() - lastPoint.getY()) >= 0.01) {
                    isSimilar = false;
                    break;
                }
            }

            if (isSimilar) return;
        }

        if (handPointsBuffer.size() >= 10) {
            handPointsBuffer.remove(0);
        }

        handPointsBuffer.add(new HandPoints(handPoints));
        isHandPointsBufferUpdated = true;
        //Log.d(TAG, "HandPoints added to buffer. point0: x" + handPoints.getPoint(0).getX() + ", y:" + handPoints.getPoint(0).getY() + " timestamp:" + handPoints.getTimestamp());
    }

    public void startDetecting() {
        Log.d(TAG, "Starting gestureDetect poller...");
        if (gestureDetectPoller == null || gestureDetectPoller.isShutdown()) {
            gestureDetectPoller = Executors.newSingleThreadScheduledExecutor();
            gestureDetectPollerFuture = gestureDetectPoller.scheduleWithFixedDelay(() -> {
                try {
                    if (isHandPointsBufferUpdated) detectGesture();
                } catch (Exception e) {
                    Log.e(TAG, "gestureDetect poll error: ", e);
                }
            }, 0, 50, TimeUnit.MILLISECONDS);
        }
    }

    private synchronized void detectGesture() {
        if (handPointsBuffer.size() < 2) {
            currentGesture = GestureType.NONE;
            return;
        }

        ArrayList<HandPoints> copyBuffer = new ArrayList<>(handPointsBuffer);
        GestureType result = engine.classify(copyBuffer);

        currentGesture = result;
        handleGesture(result);
    }

    private void handleGesture(GestureType type) {
        if (isDragging == true && type != GestureType.DRAG) {
            isDragging = false;
            gestureChangeListener.onGestureChange(GestureType.STOP_DRAG);
            Log.d(TAG, "Stop drag detected.");
            return;
        }

        switch (type) {
            case CLICK:
                if(System.currentTimeMillis() - lastGestureTimestamp < GESTURE_COOLDOWN_MS){
                    return;
                }
                lastGestureTimestamp = System.currentTimeMillis();

                Log.d("GestureDetector", "Click detected.");
                mainActivity.runOnUiThread(() ->
                        Toast.makeText(mainActivity, "Click", Toast.LENGTH_SHORT).show());
                resetGestureBuffer();
                break;

            case DRAG:
                if(isDragging == false){
                    isDragging = true;
                    type = GestureType.START_DRAG;
                    Log.d(TAG, "Start drag detected.");
                }
                lastGestureTimestamp = System.currentTimeMillis();
                Log.d("GestureDetector", "Drag detected.");
                break;

            case LEFT_SLIDE:
                if(System.currentTimeMillis() - lastGestureTimestamp < GESTURE_COOLDOWN_MS){
                    return;
                }

                lastGestureTimestamp = System.currentTimeMillis();
                Log.d("GestureDetector", "Left slide.");
                resetGestureBuffer();
                mainActivity.runOnUiThread(() ->
                        Toast.makeText(mainActivity, "Left slide", Toast.LENGTH_SHORT).show());
                break;

            case RIGHT_SLIDE:
                if(System.currentTimeMillis() - lastGestureTimestamp < GESTURE_COOLDOWN_MS){
                    return;
                }

                lastGestureTimestamp = System.currentTimeMillis();
                Log.d("GestureDetector", "Right slide.");
                resetGestureBuffer();
                mainActivity.runOnUiThread(() ->
                        Toast.makeText(mainActivity, "Right slide", Toast.LENGTH_SHORT).show());
                break;

            case SLIDING:
                lastGestureTimestamp = System.currentTimeMillis();
                Log.d("GestureDetector", "Sliding.");
                break;

            case BREAK_SLIDE:
                resetGestureBuffer();
                lastGestureTimestamp = System.currentTimeMillis();
                Log.d(TAG, "Break slide detected.");
                break;

            case FLIP:
                if(System.currentTimeMillis() - lastFlipTimestamp >= FLIP_COOLDOWN_MS){
                    Log.d("GestureDetector", "Flip.");
                    lastFlipTimestamp = System.currentTimeMillis();
                    resetGestureBuffer();
                }else{
                    return;
                }
                break;
        }
        gestureChangeListener.onGestureChange(type);
    }

    private void resetGestureBuffer() {
        handPointsBuffer.clear();
        isHandPointsBufferUpdated = false;
    }

    public void stopDetecting() {
        try {
            if (gestureDetectPollerFuture != null) {
                gestureDetectPollerFuture.cancel(true);
                gestureDetectPollerFuture = null;
            }
            if (gestureDetectPoller != null) {
                gestureDetectPoller.shutdownNow();
                gestureDetectPoller = null;
                Log.d(TAG, "gestureDetect poller stopped.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error stopping gestureDetect Poller : ", e);
        }
    }
}
