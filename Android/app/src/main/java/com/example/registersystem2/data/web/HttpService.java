package com.example.registersystem2.data.web;

import android.util.Log;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public final class HttpService implements WebAPIService {

    private static final String API_VERSION = "/api/v1";
    private static final int READ_TIME_OUT = 5000;
    private static final int Connect_TIME_OUT = 5000;
    private static final String FETCH_ALL_DATA = "/android/allData/get";
    private static final String FETCH_CLINIC_ROOM_LIST = "/android/fetchClinicRoomList";
    private static final String UPLOAD_REGISTER_DATA = "/android/checkin";
    private static final String FETCH_CLINIC_ROOM_DATA_BY_ID = "/android/fetchClinic";
    private String baseUrl = "";

    private String get(String endPoint, String requestJson) {
        HttpURLConnection con = null;
        try {
            URL url = new URL(baseUrl + endPoint);
            con = (HttpURLConnection) url.openConnection();

            // 2. Configuration (must be before accessing streams)
            con.setRequestMethod("GET");
            con.setDoInput(true);
            con.setReadTimeout(READ_TIME_OUT);
            con.setConnectTimeout(Connect_TIME_OUT);
            con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

            // *** The logic for writing to the output stream (setDoOutput(true) and getOutputStream())
            // *** remains REMOVED, as pure GET requests must not have a body.

            // 3. Read response stream (accessing getInputStream() triggers the connection)
            try (Scanner scanner = new Scanner(con.getInputStream()).useDelimiter("\\A")) {
                // FIX APPLIED: Read the response without corrupting the JSON
                String jsonResponse = scanner.hasNext() ? scanner.next() : "";
                return jsonResponse.trim();
            }

        } catch (Exception e) {
            System.err.println("WebAPIService GET failed for endpoint: " + endPoint);
            e.printStackTrace();
        } finally {
            if (con != null)
                con.disconnect();
        }
        return null;
    }

    private String post(String endPoint, String requestJson) {
        HttpURLConnection con = null;
        try {
            URL url = new URL(baseUrl + endPoint);
            con = (HttpURLConnection) url.openConnection();

            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setDoOutput(true);
            con.setDoInput(true);
            con.setReadTimeout(READ_TIME_OUT);
            con.setConnectTimeout(Connect_TIME_OUT);
            con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            con.connect();

            try (DataOutputStream output = new DataOutputStream(con.getOutputStream())) {
                if (requestJson != null)
                    output.writeBytes(requestJson);

                output.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            try (Scanner scanner = new Scanner(con.getInputStream()).useDelimiter("\\A")) {
                return scanner.hasNext() ? scanner.next() : "";
            } catch (Exception e) {
                Log.d("HttpService", "Error reading response: " + e.getMessage());
                e.printStackTrace();
                throw new RuntimeException(e);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (con != null)
                con.disconnect();
        }
        return null;
    }

    @Override
    public void setBaseUrl(String ip, int port) {
        this.baseUrl = "http://" + ip + ":" + port + API_VERSION;
        Log.d("HttpService", "Base URL set to: " + this.baseUrl);
    }

    @Override
    public String fetchAllData() {
        final String[] result = {null};

        Thread thread = new Thread(() -> {
            result[0] = get(FETCH_ALL_DATA, null);
        });
        thread.start();

        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        return result[0];
    }

    @Override
    public String fetchClinicRoomList() {
        final String[] result = {null};

        Thread thread = new Thread(() -> {
            result[0] = get(FETCH_CLINIC_ROOM_LIST, null);
        });
        thread.start();

        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        return result[0];
    }

    @Override
    public String fetchClinicRoomDataById(String roomDataJson) {
        final String[] result = {null};

        //create a thread to run post
        Thread thread = new Thread(() -> {
            result[0] = post(FETCH_CLINIC_ROOM_DATA_BY_ID, roomDataJson);
        });
        thread.start();

        //wait for the thread to finish
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        return result[0];
    }

    @Override
    public String uploadRegisterData(String registerDataJson) {
        final String[] result = {null};

        Thread thread = new Thread(() -> {
            result[0] = post(UPLOAD_REGISTER_DATA, registerDataJson);
        });
        thread.start();

        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        return result[0];
    }

}