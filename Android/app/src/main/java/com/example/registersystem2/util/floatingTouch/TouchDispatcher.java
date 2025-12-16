package com.example.registersystem2.util.floatingTouch;

import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import com.example.registersystem2.form.main.MainActivity;
import com.example.registersystem2.form.main.MainPresenter;

public class TouchDispatcher {
    private final String TAG = "TouchDispatcher";
    private MainPresenter mainPresenter;
    private MainActivity mainActivity;

    //constructor
    public TouchDispatcher(MainPresenter mainPresenter, MainActivity context) {
        this.mainActivity = context;
        this.mainPresenter = mainPresenter;
    }

    public void dispatchClickGesture(int x, int y) {
        // Implement the logic to handle tap gesture
        MotionEvent eventDown = MotionEvent.obtain(
                SystemClock.uptimeMillis(),
                SystemClock.uptimeMillis(),
                MotionEvent.ACTION_DOWN,
                x,
                y,
                0
        );

        MotionEvent eventUp = MotionEvent.obtain(
                SystemClock.uptimeMillis(),
                SystemClock.uptimeMillis(),
                MotionEvent.ACTION_UP,
                x,
                y,
                0
        );

        mainActivity.runOnUiThread(() -> {
            mainActivity.dispatchTouchEvent(eventDown);
            mainActivity.dispatchTouchEvent(eventUp);
            Log.d(TAG, "Dispatched click at: (" + x + ", " + y + ")");
        });
    }

    public void dispatchDragGesture(int x, int y) {
        // Implement the logic to handle drag gesture
        MotionEvent event = MotionEvent.obtain(
                SystemClock.uptimeMillis(),
                SystemClock.uptimeMillis(),
                MotionEvent.ACTION_MOVE,
                x,
                y,
                0
        );

        mainActivity.runOnUiThread(() -> {
            mainActivity.dispatchTouchEvent(event);
            Log.d(TAG, "Dispatched drag from: (" + x + ", " + y + ")");
        });
    }

    public void startDragGesture(int x, int y) {
        // Implement the logic to handle drag start gesture
        MotionEvent event = MotionEvent.obtain(
                SystemClock.uptimeMillis(),
                SystemClock.uptimeMillis(),
                MotionEvent.ACTION_DOWN,
                x,
                y,
                0
        );

        mainActivity.runOnUiThread(() -> {
            mainActivity.dispatchTouchEvent(event);
            Log.d(TAG, "Dispatched drag start at: (" + x + ", " + y + ")");
        });
    }

    public void endDragGesture(int x, int y) {
        // Implement the logic to handle drag end gesture
        MotionEvent event = MotionEvent.obtain(
                SystemClock.uptimeMillis(),
                SystemClock.uptimeMillis(),
                MotionEvent.ACTION_UP,
                x,
                y,
                0
        );

        mainActivity.runOnUiThread(() -> {
            mainActivity.dispatchTouchEvent(event);
            Log.d(TAG, "Dispatched drag end at: (" + x + ", " + y + ")");
        });
    }

    public void dispatchFlipGesture() {
        mainActivity.runOnUiThread(() -> {
            mainPresenter.showRegisterDialog();
            Log.d(TAG, "Dispatched flip gesture to show register dialog.");
        });
    }

    public void dispatchLeftSlide() {
        mainActivity.runOnUiThread(() -> {
            mainPresenter.nextClinicRoom();
            Log.d(TAG, "Dispatched gesture to next clinic room.");
        });
    }

    public void dispatchRightSlide() {
        mainActivity.runOnUiThread(() -> {
            mainPresenter.previousClinicRoom();
            Log.d(TAG, "Dispatched gesture to previous clinic room.");
        });
    }
}
