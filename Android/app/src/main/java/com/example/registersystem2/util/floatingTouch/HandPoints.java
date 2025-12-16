package com.example.registersystem2.util.floatingTouch;

public class HandPoints {

    public enum HandLandmark {
        WRIST
        ,THUMB_CMC
        ,THUMB_MCP
        ,THUMB_IP
        ,THUMB_TIP
        ,INDEX_FINGER_MCP
        ,INDEX_FINGER_PIP
        ,INDEX_FINGER_DIP
        ,INDEX_FINGER_TIP
        ,MIDDLE_FINGER_MCP
        ,MIDDLE_FINGER_PIP
        ,MIDDLE_FINGER_DIP
        ,MIDDLE_FINGER_TIP
        ,RING_FINGER_MCP
        ,RING_FINGER_PIP
        ,RING_FINGER_DIP
        ,RING_FINGER_TIP
        ,PINKY_MCP
        ,PINKY_PIP
        ,PINKY_DIP
        ,PINKY_TIP
    }

    private HandPointData[] points;
    private long timestamp;

    public HandPoints() {
        this.points = new HandPointData[HandLandmark.values().length];

        for (HandLandmark lm : HandLandmark.values()) {
            this.points[lm.ordinal()] = new HandPointData(0, 0);
        }

        this.timestamp = System.currentTimeMillis();
    }

    //copy constructor
    public HandPoints(HandPoints other) {
        this.points = new HandPointData[HandLandmark.values().length];
        this.timestamp = other.getTimestamp();

        for (HandLandmark lm : HandLandmark.values()) {
            HandPointData otherPoint = other.getPoint(lm);
            this.points[lm.ordinal()] = new HandPointData(otherPoint.getX(), otherPoint.getY());
        }
    }

    public HandPointData getPoint(HandLandmark landmark) {
        return points[landmark.ordinal()];
    }

    public HandPointData getPoint(int index) {
        return points[index]; // 假設 getX() 是 HandPointData 的方法
    }

    public HandPointData[] getAllPoints() {
        return points;
    }

    public int getSize() {
        return points.length;
    }

    public void setPoint(HandLandmark landmark, double x, double y) {
        this.points[landmark.ordinal()].setPoint(x, y);
        this.timestamp = System.currentTimeMillis();
    }

    public void setPoint(int landmarkIndex, double x, double y) {
        if (landmarkIndex < 0 || landmarkIndex >= points.length) {
            throw new IndexOutOfBoundsException("Invalid landmark index: " + landmarkIndex);
        }

        this.points[landmarkIndex].setPoint(x, y);
        this.timestamp = System.currentTimeMillis();
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void resetAll() {
        for (HandPointData p : points) {
            p.setPoint(0, 0);
        }
    }
}

