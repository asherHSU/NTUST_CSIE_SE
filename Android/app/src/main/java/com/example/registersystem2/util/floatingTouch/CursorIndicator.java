package com.example.registersystem2.util.floatingTouch;

import com.example.registersystem2.R;

import android.content.Context;
import android.view.WindowManager;
import android.widget.ImageView;
import android.view.Gravity;
import android.view.ViewGroup.LayoutParams;
import android.util.DisplayMetrics;
import android.view.Display;
import android.util.Log;
import com.example.registersystem2.form.main.MainActivity;

public class CursorIndicator {
    private MainActivity mainActivity;
    private static final String TAG = "CursorIndicator";
    private int offsetX, offsetY;
    private double offsetScaleX, offsetScaleY;
    private double showingX, showingY;
    private double smoothedX, smoothedY, baseX, baseY;
    private boolean mirrorX = true;
    private boolean isActive;
    private int screenWidth, screenHeight;

    private WindowManager windowManager;
    private ImageView cursorView;
    private WindowManager.LayoutParams params;

    public CursorIndicator(Context context){
        windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        mainActivity = (MainActivity) context;

        DisplayMetrics displayMetrics = new DisplayMetrics();
        Display display = windowManager.getDefaultDisplay();
        display.getRealMetrics(displayMetrics);
        screenWidth = displayMetrics.widthPixels;
        screenHeight = displayMetrics.heightPixels;

        cursorView = new ImageView(context);
        cursorView.setImageResource(R.drawable.arrow_selector_tool_24px);

        params = new WindowManager.LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                android.graphics.PixelFormat.TRANSLUCENT
        );

        // 使用畫面中心作為原點
        params.gravity = Gravity.CENTER;
        params.x = 0;
        params.y = 0;

        // 調整預設 offset 與 scale（可透過 setter 調整）
        offsetX = 0;
        offsetY = 0;
        offsetScaleX = 3.0;
        offsetScaleY = 3.5;
        isActive = false;

        showingX = 0.0;
        showingY = 0.0;

        smoothedX = 0.0;
        smoothedY = 0.0;
    }

    // 確保 add/remove 在 UI thread 執行，並以 isActive 避免重複 add/remove
    public void setCursorActive(boolean active){
        if (active && !isActive) {
            try {
                mainActivity.runOnUiThread(() -> {
                    try {
                        windowManager.addView(cursorView, params);
                        isActive = true;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (!active && isActive) {
            try {
                mainActivity.runOnUiThread(() -> {
                    try {
                        windowManager.removeView(cursorView);
                        isActive = false;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void updateCursorPosition(HandPoints points){
        if (points == null) {
            // 沒有資料時確保游標隱藏
            setCursorActive(false);
            return;
        }

        try {
            HandPointData indexTip = points.getPoint(HandPoints.HandLandmark.WRIST);

            boolean handDetected = indexTip != null &&
                    !(indexTip.getX() == 0.0 && indexTip.getY() == 0.0);

            if (!handDetected) {
                // 未偵測到手：隱藏游標並結束
                setCursorActive(false);
                return;
            } else {
                // 偵測到手：確保游標顯示
                setCursorActive(true);
            }

            // 到這裡代表有手且游標已顯示，可以更新位置
            double normX = indexTip.getX();
            double normY = indexTip.getY();
            double mappedX = mirrorX ? (1.0 - normX) : normX;
            Log.d(TAG, "indexTip normalized raw=(" + normX + "," + normY + ") mappedX=" + mappedX);

            // 以畫面中心為原點：將 normalized 從 [0,1] 轉為以 0.5 為中心的偏移
            double centeredNormX = mappedX - 0.5; // 正值向右
            double centeredNormY = normY - 0.5;   // 正值向下

            int centerX = screenWidth / 2;
            int centerY = screenHeight / 2;

            int newAbsX = (int)(centerX + (centeredNormX * screenWidth * offsetScaleX) + offsetX);
            int newAbsY = (int)(centerY + (centeredNormY * screenHeight * offsetScaleY) + offsetY);

            int cursorW = cursorView.getWidth();
            int cursorH = cursorView.getHeight();
            if (cursorW <= 0) cursorW = (int)(48 * displayMetricsDensityFallback());
            if (cursorH <= 0) cursorH = (int)(48 * displayMetricsDensityFallback());

            // 限制絕對座標在畫面範圍內 (以左上為 0,0)
            newAbsX = Math.max(0, Math.min(newAbsX, screenWidth - cursorW));
            newAbsY = Math.max(0, Math.min(newAbsY, screenHeight - cursorH));
            Log.d(TAG, "abs: x=" + newAbsX + " y=" + newAbsY);

            // 平滑處理
            float smooth = 0.3f;    // 防抖
            float follow = 1.7f;    // 跟手速度

            baseX = smooth * newAbsX + (1 - smooth) * baseX;   // 穩定底層
            smoothedX = follow * baseX + (1 - follow) * smoothedX; // 加速靠近
            baseY = smooth * newAbsY + (1 - smooth) * baseY;   // 穩定底層
            smoothedY = follow * baseY + (1 - follow) * smoothedY; // 加速靠近

            // 轉回以中心為原點的 x,y 傳給 params
            params.x = (int)smoothedX - centerX;
            params.y = (int)smoothedY - centerY;

            mainActivity.runOnUiThread(() -> {
                try {
                    windowManager.updateViewLayout(cursorView, params);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            // 儲存目前顯示的絕對位置（左上座標）
            showingX = newAbsX;
            showingY = newAbsY;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private float displayMetricsDensityFallback() {
        try {
            DisplayMetrics dm = new DisplayMetrics();
            Display display = windowManager.getDefaultDisplay();
            display.getRealMetrics(dm);
            return dm.density;
        } catch (Exception e) {
            return 1.0f;
        }
    }

    public void setOffset(int offsetX, int offsetY){
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    public void setOffsetScale(double offsetScaleX, double offsetScaleY){
        this.offsetScaleX = offsetScaleX;
        this.offsetScaleY = offsetScaleY;
    }

    public void setMirrorX(boolean mirrorX) {
        this.mirrorX = mirrorX;
    }

    public double getShowingX() {
        return showingX;
    }

    public double getShowingY() {
        return showingY;
    }
}