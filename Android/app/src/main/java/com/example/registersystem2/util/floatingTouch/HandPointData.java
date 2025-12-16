package com.example.registersystem2.util.floatingTouch;

public class HandPointData {
    private double x,y;

    public HandPointData(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // getter / setter
    public void setPoint(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }
}
