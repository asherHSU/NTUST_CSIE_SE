package com.example.registersystem2.util.floatingTouch.GestureHandler;

import com.example.registersystem2.util.floatingTouch.HandPointData;
import com.example.registersystem2.util.floatingTouch.HandPoints;

import java.util.ArrayList;

public class GestureUtils {
    public static HandPoints getFirstFingerClose(ArrayList<HandPoints> handPointBuffer) {
        if (handPointBuffer == null || handPointBuffer.isEmpty()) return null;
        for (HandPoints point : handPointBuffer) {
            if (point == null) continue;
            HandPointData p1 = point.getPoint(HandPoints.HandLandmark.INDEX_FINGER_TIP);
            HandPointData p2 = point.getPoint(HandPoints.HandLandmark.THUMB_TIP);
            if (isFingerClosed(p1, p2)) {
                return point;
            }
        }
        return null;
    }

    public static boolean isFingerClosed(HandPointData p1, HandPointData p2) {
        double distance = getDistance(p1, p2);
        return distance < 0.04;
    }

    public static double getDistance(HandPointData p1, HandPointData p2) {
        return Math.sqrt(Math.pow(p1.getX() - p2.getX(), 2) + Math.pow(p1.getY() - p2.getY(), 2));
    }
}
