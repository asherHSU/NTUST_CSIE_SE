package com.example.registersystem2.data.databaseModel;

import com.google.gson.annotations.SerializedName;

import java.time.OffsetDateTime;

/**
 * 掛號資料物件
 * Level 1
 */
public final class RegisterData {
    private final int id;
    @SerializedName("patient")
    private int patientId;
    @SerializedName("doctor")
    private int doctorId;
    @SerializedName("registerStatus")
    private int registerStatusId;
    private transient Patient patient;
    private transient Doctor doctor;
    private OffsetDateTime time;
    private transient RegisterStatus status;

    /**
     * 假建構子
     */
    public RegisterData() {
        this.id = -1;
    }

    /**
     * 真建構子
     *
     * @param id      掛號資料id
     * @param patient 病患
     * @param doctor  醫生
     * @param time    掛號時間
     * @param status  掛號狀態
     */
    public RegisterData(int id, Patient patient, Doctor doctor, OffsetDateTime time, RegisterStatus status) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.time = time;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public int getRegisterStatusId() {
        return registerStatusId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public OffsetDateTime getTime() {
        return time;
    }

    public RegisterStatus getStatus() {
        return status;
    }

    public void setStatus(RegisterStatus status) {
        this.status = status;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public void setTime(OffsetDateTime time) {
        this.time = time;
    }

}
