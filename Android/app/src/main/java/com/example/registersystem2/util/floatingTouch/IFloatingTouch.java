package com.example.registersystem2.util.floatingTouch;

/**
 * 定義應用程式中控制浮動觸控功能的介面
 */
public interface IFloatingTouch {

    /**
     * 啟動浮動觸控功能。
     */
    void startFloatingTouch();

    /**
     * 停止浮動觸控功能。
     */
    void stopFloatingTouch();

    void setSensitivity(float sensitivity);

    boolean isFloatingTouchActive();

}