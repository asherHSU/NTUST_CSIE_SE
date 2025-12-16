package com.example.registersystem2.util.floatingTouch;

public enum GestureType {
    NONE(0),
    CLICK(1),
    START_DRAG(2),
    DRAG(3),
    STOP_DRAG(4),
    LEFT_SLIDE(5),
    RIGHT_SLIDE(6),
    SLIDING(7),
    BREAK_SLIDE(8),
    FLIP(9);

    private int value;

    GestureType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static GestureType fromInt(int v) {
        for (GestureType g : values()) {
            if (g.value == v) return g;
        }
        return NONE;
    }
}