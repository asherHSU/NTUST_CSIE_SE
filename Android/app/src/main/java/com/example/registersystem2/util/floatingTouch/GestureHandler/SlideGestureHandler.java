package com.example.registersystem2.util.floatingTouch.GestureHandler;

import android.util.Log;
import com.example.registersystem2.util.floatingTouch.GestureType;
import com.example.registersystem2.util.floatingTouch.HandPointData;
import com.example.registersystem2.util.floatingTouch.HandPoints;

import java.util.ArrayList;

public class SlideGestureHandler implements IGestureHandler {
    private static final String TAG = "SlideGestureHandler";

    private static final double PINCH_DISTANCE_THRESHOLD = 0.1; // 三指捏合距離閾值
    private static final double SLIDE_MIN_DISTANCE = 0.08;       // 最小滑動距離
    private static final int MIN_BUFFER_SIZE = 2;                // 最小幀數

    @Override
    public GestureType detect(ArrayList<HandPoints> buffer) {
        if (buffer == null || buffer.size() < MIN_BUFFER_SIZE) {
            Log.d(TAG, "Buffer too small or null, size=" + (buffer == null ? -1 : buffer.size()));
            return GestureType.NONE;
        }

        int pinchStart = findPinchStartIndex(buffer);
        if (pinchStart < 0) {
            return GestureType.NONE;
        }

        HandPoints startFrame = buffer.get(pinchStart);
        HandPoints nextFrame = (pinchStart + 1 < buffer.size()) ? buffer.get(pinchStart + 1) : null;
        HandPoints endFrame = buffer.get(buffer.size() - 1);

        HandPointData[] start = getFingerTriple(startFrame);
        HandPointData[] end = getFingerTriple(endFrame);
        HandPointData[] next = (nextFrame != null) ? getFingerTriple(nextFrame) : null;

        if (start == null || end == null || next == null) {
            return GestureType.NONE;
        }

        double startX = (start[0].getX() + start[1].getX() + start[2].getX()) / 3.0;
        double nextX = (next[0].getX() + next[1].getX() + next[2].getX()) / 3.0;
        double endX = (end[0].getX() + end[1].getX() + end[2].getX()) / 3.0;

        double initialDeltaX = nextX - startX; // 捏合後的初始方向
        double deltaX = endX - startX;         // 整段位移方向

        // 反方向則不判定滑動
        if (Math.signum(deltaX) != Math.signum(initialDeltaX)) {
            Log.d(TAG, "Opposite direction detected. initialDeltaX=" + initialDeltaX + ", deltaX=" + deltaX);
            return GestureType.BREAK_SLIDE;
        }

        if (Math.abs(deltaX) < SLIDE_MIN_DISTANCE) {
            Log.d(TAG, "Slide distance too small: deltaX=" + deltaX);
            return GestureType.SLIDING;
        }

        GestureType result = (deltaX < 0) ? GestureType.RIGHT_SLIDE : GestureType.LEFT_SLIDE;
        Log.d(TAG, "Gesture detected: " + result + " with deltaX=" + deltaX);
        return result;
    }

    private int findPinchStartIndex(ArrayList<HandPoints> buffer) {
        int limit = buffer.size() - 2;
        for (int i = 0; i <= limit; i++) {
            HandPoints hp = buffer.get(i);
            if (hp == null) continue;

            HandPointData thumb = hp.getPoint(HandPoints.HandLandmark.THUMB_TIP);
            HandPointData index = hp.getPoint(HandPoints.HandLandmark.INDEX_FINGER_TIP);
            HandPointData middle = hp.getPoint(HandPoints.HandLandmark.MIDDLE_FINGER_TIP);
            if (thumb == null || index == null || middle == null) {
                continue;
            }

            if (isPinch(new HandPointData[]{thumb, index, middle}, false)) {
                return i;
            }

        }
        return -1;
    }

    // fingerTips[0]=thumb, [1]=index, [2]=middle
    private boolean isPinch(HandPointData[] fingerTips, boolean debug) {
        double dTI = distance(fingerTips[0], fingerTips[1]);
        double dTM = distance(fingerTips[0], fingerTips[2]);
        double dIM = distance(fingerTips[1], fingerTips[2]);
        boolean pinch = dTI < PINCH_DISTANCE_THRESHOLD
                && dTM < PINCH_DISTANCE_THRESHOLD
                && dIM < PINCH_DISTANCE_THRESHOLD;

        if (debug) {
            Log.d(TAG, String.format("isPinch check: dTI=%.4f, dTM=%.4f, dIM=%.4f, pinch=%b",
                    dTI, dTM, dIM, pinch));
        }
        return pinch;
    }

    /**
     * 取得拇指、食指、中指
     */
    private HandPointData[] getFingerTriple(HandPoints hp) {
        HandPointData thumb = hp.getPoint(HandPoints.HandLandmark.THUMB_TIP);
        HandPointData index = hp.getPoint(HandPoints.HandLandmark.INDEX_FINGER_TIP);
        HandPointData middle = hp.getPoint(HandPoints.HandLandmark.MIDDLE_FINGER_TIP);

        if (thumb == null || index == null || middle == null) {
            return null;
        }
        return new HandPointData[]{thumb, index, middle};
    }

    private double distance(HandPointData a, HandPointData b) {
        if (a == null || b == null) {
            Log.w(TAG, "Distance called with null points");
            return Double.MAX_VALUE;
        }
        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }
}
