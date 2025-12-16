package com.example.registersystem2.data.databaseModel;

import com.google.gson.annotations.SerializedName;

/**
 * 診間物件
 * Level 1
 */
public final class ClinicRoom {
    private final int id;
    @SerializedName("subject")
    private int subjectId;
    private transient Subject subject;
    private int nowNumber;
    private String name;
    private boolean isActive;

    /**
     * 假建構子
     */
    public ClinicRoom() {
        this.id = -1;
    }

    /**
     * 真建構子
     *
     * @param id        診間編號
     * @param subject   科別
     * @param nowNumber 現在號碼
     * @param isActive  是否啟用
     */
    public ClinicRoom(int id, Subject subject, int nowNumber, String name, boolean isActive) {
        this.id = id;
        this.nowNumber = nowNumber;
        this.subject = subject;
        this.name = name;
        this.isActive = isActive;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public int getNowNumber() {
        return nowNumber;
    }

    public void setNowNumber(int nowNumber) {
        this.nowNumber = nowNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public int getId() {
        return id;
    }
}
