package com.example.registersystem2.util.floatingTouch;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.Arrays;
import java.util.HashSet;
import android.os.Handler;
import android.os.Looper;


import java.util.Set;

public class CameraPreviewRender extends View {
    private Paint paint;
    private HandDetector handDetector;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final int FRAME_INTERVAL = 33; // 60fps (16ms). 若要 30fps 改成 33

    public CameraPreviewRender(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CameraPreviewRender(Context context) {
        super(context);
        init();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        handler.post(redrawTask);  // View 已 attach，開始重繪
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        handler.removeCallbacks(redrawTask); // 避免 memory leak
    }

    private final Runnable redrawTask = new Runnable() {
        @Override
        public void run() {
            invalidate();                 // 安排一次重繪
            handler.postDelayed(this, FRAME_INTERVAL);  // 固定間隔
        }
    };

    private void init() {
        paint = new Paint();
        paint.setColor(0xFFFF0000); // 红色
        paint.setStyle(Paint.Style.FILL); // 填充样式
        paint.setStrokeWidth(10f);   // 設定線條寬度，讓它更明顯
        paint.setAntiAlias(true);
    }

    // 旋轉畫面
    private void rotateCanvas(Canvas canvas, float rotationDegrees) {
        float pivotX = getWidth() / 2f;
        float pivotY = getHeight() / 2f;
        canvas.save();
        canvas.rotate(rotationDegrees, pivotX, pivotY);
    }

    // 翻轉
    private void flipCanvas(Canvas canvas, boolean horizontal, boolean vertical) {
        float scaleX = horizontal ? -1 : 1;
        float scaleY = vertical ? -1 : 1;
        canvas.scale(scaleX, scaleY, getWidth() / 2, getHeight() / 2);
    }

    public void setHandDetector(HandDetector handDetector) {
        this.handDetector = handDetector;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // draw
        if (handDetector != null) {

            rotateCanvas(canvas, 0f);
            flipCanvas(canvas, true, false);

            // point
            //輔助取得需要的HandPointData索引
            Set<Integer> neededHandPoint = new HashSet<>(Arrays.asList(0, 4, 8, 3, 5, 9, 13, 17)); // WRIST, INDEX_FINGER_MCP, INDEX_FINGER_TIP, THUMB_CMC, MIDDLE_FINGER_MCP, MIDDLE_FINGER_TIP, RING_FINGER_MCP, PINKY_MCP
            HandPoints handPointData = handDetector.getLeastHandPoint();

            for (int i = 0; i < handPointData.getSize(); i++) {
                
                if(!neededHandPoint.contains(i)) {
                    continue; // 跳過不需要的點
                }
                HandPointData handPoint = handPointData.getPoint(i);
                float radius = 20f; // 圓點半徑，可以稍微調大一點比較清楚
                canvas.drawCircle((float)handPoint.getX() * getWidth(), (float)handPoint.getY() * getHeight(), radius, paint);
            }

            //draw line
            // now node  {0, 4, 8, 3, 5, 9, 13, 17}  <- 這是 MediaPipe 原始的索引
            int[][] lineNode = {
                    {0, 3},     // WRIST(0) <-> THUMB_CMC(3)
                    {0, 5},     // WRIST(0) <-> INDEX_FINGER_MCP(5)
                    {0, 17},    // WRIST(0) <-> PINKY_MCP(17)
                    {4, 3},     // THUMB_TIP(4) <-> THUMB_CMC(3)
                    {8, 5},     // INDEX_FINGER_TIP(8) <-> INDEX_FINGER_MCP(5)
                    {5, 9},     // INDEX_FINGER_MCP(5) <-> MIDDLE_FINGER_MCP(9)
                    {9, 13},    // MIDDLE_FINGER_MCP(9) <-> RING_FINGER_MCP(13)
                    {13, 17}    // RING_FINGER_MCP(13) <-> PINKY_MCP(17)
            };

            for (int[] pair : lineNode) {
                // 獲取起始點和結束點在 handPointData 陣列中的索引
                int startNodeIndex = pair[0];
                int endNodeIndex = pair[1];

                // 獲取起始點和結束點的座標物件
                HandPointData startPoint = handPointData.getPoint(startNodeIndex);
                HandPointData endPoint = handPointData.getPoint(endNodeIndex);

                // 3. 呼叫 canvas.drawLine() 繪製線條
                // 同樣需要將正規化座標轉換為螢幕座標
                canvas.drawLine(
                        (float)startPoint.getX() * getWidth(),
                        (float)startPoint.getY() * getHeight(),
                        (float)endPoint.getX() * getWidth(),
                        (float)endPoint.getY() * getHeight(),
                        paint
                );
            }
        }
        canvas.restore();
    }
}