package com.example.registersystem2.form.dialog;

/**
 * SeverIpDialog的Listener介面
 */
public interface ServerIpDialogListener {
    /**
     * 確定按鈕已點擊
     * @param ip 伺服器IP
     * @param port 伺服器Port
     */
    void setServerIp(String ip, int port);

    /**
     * 取得伺服器IP
     * @return 伺服器IP
     */
    String getServerIp();

    /**
     * 取得伺服器Port
     * @return 伺服器Port
     */
    int getServerPort();
}
