package com.example.registersystem2.data.databaseModel;

import com.google.gson.annotations.SerializedName;

/**
 * 醫生與診間關聯物件
 * Level 2
 */
public final class DoctorRoomAssociation {
    private final int id;
    @SerializedName("doctor")
    private int doctorId;
    @SerializedName("clinicRoom")
    private int clinicRoomId;
    private transient Doctor doctor;
    private transient ClinicRoom clinicRoom;

    /**
     * 假建構子
     */
    public DoctorRoomAssociation() {
        this.id = -1;
    }

    /**
     * 真建構子
     *
     * @param id         關聯id
     * @param doctor     醫生
     * @param clinicRoom 診間
     */
    public DoctorRoomAssociation(int id, Doctor doctor, ClinicRoom clinicRoom) {
        this.id = id;
        this.doctor = doctor;
        this.clinicRoom = clinicRoom;
    }

    public int getId() {
        return id;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public int getClinicRoomId() {
        return clinicRoomId;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public ClinicRoom getClinicRoom() {
        return clinicRoom;
    }

    public void setClinicRoom(ClinicRoom clinicRoom) {
        this.clinicRoom = clinicRoom;
    }

}
