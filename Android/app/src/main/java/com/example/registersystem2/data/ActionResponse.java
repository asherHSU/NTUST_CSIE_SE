package com.example.registersystem2.data;

/**
 * 操作結果回傳物件
 */
public final class ActionResponse {

    private final boolean isSuccess;
    private final String message;

    public ActionResponse(boolean isSuccess, String message) {
        this.isSuccess = isSuccess;
        this.message = message;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public String getMessage() {
        return message;
    }
}