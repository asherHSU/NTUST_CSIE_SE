package com.example.registersystem2.data;

/**
 * 儲存應用程式執行中的資料
 */
public class RuntimeDataStorage {
    /**
     * IPv4 正則表達式 (0.0.0.0 ~ 255.255.255.255)
     */
    private static final String IPV4_REGEX = "^((25[0-5]|2[0-4][0-9]|1[0-9][0-9]|[1-9]?[0-9])\\.){3}(25[0-5]|2[0-4][0-9]|1[0-9][0-9]|[1-9]?[0-9])$";
    public static final int DEFAULT_OPERATION_SENSITIVITY = 35;
    public static final int MAX_OPERATION_SENSITIVITY = 100;
    public static final int MIN_OPERATION_SENSITIVITY = 1;

    private int operationSensitivity;
    private String serverIp;
    private int serverPort;

    private RuntimeDataStorage() {
        this.operationSensitivity = DEFAULT_OPERATION_SENSITIVITY;
        this.serverIp = "10.26.166.42";
        this.serverPort = 5000;
    }

    public static RuntimeDataStorage newInstance() {
        return new RuntimeDataStorage();
    }

    public int getOperationSensitivity() {
        return operationSensitivity;
    }

    public void setOperationSensitivity(int sensitivity) {
        if (sensitivity < MIN_OPERATION_SENSITIVITY)
            this.operationSensitivity = MIN_OPERATION_SENSITIVITY;
        else
            this.operationSensitivity = Math.min(sensitivity, MAX_OPERATION_SENSITIVITY);
    }

    public String getServerIp() {
        return serverIp;
    }

    /**
     * 設定伺服器 IP
     * @param ip 伺服器 IP
     * @return 是否設定成功
     */
    public boolean setServerIp(String ip) {
        if (!ip.matches(IPV4_REGEX))
            return false;

        this.serverIp = ip;
        return true;
    }

    public int getServerPort() {
        return serverPort;
    }

    /**
     * 設定伺服器 Port
     * @param port 伺服器 Port
     * @return 是否設定成功
     */
    public boolean setServerPort(int port) {
        if (port < 1 || port > 65535)
            return false;

        this.serverPort = port;
        return true;
    }
}
