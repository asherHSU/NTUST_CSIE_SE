package com.example.registersystem2.util.floatingTouch.GestureHandler;

import com.example.registersystem2.util.floatingTouch.HandPointData;
import com.example.registersystem2.util.floatingTouch.HandPoints;

public class DynamicGestureInfo {
    private HandPoints.HandLandmark leftPoint;
    private HandPoints.HandLandmark rightPoint;
    private Double speed;

    public DynamicGestureInfo(HandPoints prev, HandPoints curr) {
        if (prev == null || curr == null) return;

        determineSide(curr);
        computeSpeed(prev, curr);
    }

    public boolean isValid() {
        return leftPoint != null && rightPoint != null;
    }

    private void determineSide(HandPoints curr) {
        double indexX = curr.getPoint(HandPoints.HandLandmark.INDEX_FINGER_MCP).getX();
        double pinkyX = curr.getPoint(HandPoints.HandLandmark.PINKY_MCP).getX();

        if (indexX > pinkyX) {
            leftPoint = HandPoints.HandLandmark.PINKY_MCP;
            rightPoint = HandPoints.HandLandmark.INDEX_FINGER_MCP;
        } else {
            leftPoint = HandPoints.HandLandmark.INDEX_FINGER_MCP;
            rightPoint = HandPoints.HandLandmark.PINKY_MCP;
        }
    }

    private void computeSpeed(HandPoints p1, HandPoints p2) {
        long diff = p2.getTimestamp() - p1.getTimestamp();
        if (diff <= 0) {
            speed = 0.0;
            return;
        }

        HandPointData w1 = p1.getPoint(HandPoints.HandLandmark.WRIST);
        HandPointData w2 = p2.getPoint(HandPoints.HandLandmark.WRIST);
        speed = (w1.getX() - w2.getX()) / diff;
    }

    public boolean isSideSwappedComparedTo(DynamicGestureInfo other) {
        if (other == null || !other.isValid() || !this.isValid()) return false;
        return this.leftPoint != other.leftPoint || this.rightPoint != other.rightPoint;
    }

    public double getSpeed() {
        return speed;
    }
}
