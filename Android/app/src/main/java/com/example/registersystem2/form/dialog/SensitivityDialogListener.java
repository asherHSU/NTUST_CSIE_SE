package com.example.registersystem2.form.dialog;

/**
 * SensitivityDialog的Listener介面
 */
public interface SensitivityDialogListener {
    /**
     * 取消變更並回復至原始操作靈敏度
     * @param originalSensitivity 原始操作靈敏度
     */
    void cancelOriginalSensitivity(int originalSensitivity);

    /**
     * 增加操作靈敏度
     * @param amount 增加值
     */
    void increaseOperationSensitivity(int amount);

    /**
     * 減少操作靈敏度
     * @param amount 減少值
     */
    void decreaseOperationSensitivity(int amount);

    /**
     * 取得操作靈敏度
     * @return 操作靈敏度
     */
    int getOperationSensitivity();
}
