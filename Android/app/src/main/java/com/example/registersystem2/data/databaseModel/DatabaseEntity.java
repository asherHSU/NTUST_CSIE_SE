package com.example.registersystem2.data.databaseModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 資料庫實體物件
 */
public final class DatabaseEntity {
    private final Map<Integer, Patient> patients;
    private final Map<Integer, Doctor> doctors;
    private final Map<Integer, Subject> subjects;
    private final Map<Integer, ClinicRoom> clinicRooms;
    private final Map<Integer, DoctorRoomAssociation> doctorRoomAssociations;
    private final Map<Integer, RegisterData> registerDatas;
    private final Map<Integer, RegisterStatus> registerStatuses;


    private DatabaseEntity() {
        patients = new HashMap<>();
        doctors = new HashMap<>();
        subjects = new HashMap<>();
        clinicRooms = new HashMap<>();
        doctorRoomAssociations = new HashMap<>();
        registerDatas = new HashMap<>();
        registerStatuses = new HashMap<>();
    }

    public static DatabaseEntity newInstance() {
        return new DatabaseEntity();
    }

    public void clearData(){
        patients.clear();
        doctors.clear();
        subjects.clear();
        clinicRooms.clear();
        doctorRoomAssociations.clear();
        registerDatas.clear();
        registerStatuses.clear();
    }

    public Patient getPatientById(int id) {
        return patients.get(id);
    }

    public List<Patient> getPatientList() {
        return new ArrayList<>(patients.values());
    }

    public void addPatient(Patient patient) {
        patients.put(patient.getId(), patient);
    }

    public Doctor getDoctorById(int id) {
        return doctors.get(id);
    }

    public Doctor getDoctorByClinicRoom(ClinicRoom room) {
        if (room == null) return null;

        for (DoctorRoomAssociation association : doctorRoomAssociations.values()) {
            if (association.getClinicRoom().getId() == room.getId()) {
                return association.getDoctor();
            }
        }
        return null;
    }

    public List<Doctor> getDoctorList() {
        return new ArrayList<>(doctors.values());
    }

    public void addDoctor(Doctor doctor) {
        doctors.put(doctor.getId(), doctor);
    }

    public Subject getSubjectById(int id) {
        return subjects.get(id);
    }

    public List<Subject> getSubjectList() {
        return new ArrayList<>(subjects.values());
    }

    public void addSubject(Subject subject) {
        subjects.put(subject.getId(), subject);
    }

    public ClinicRoom getClinicRoomById(int id) {
        return clinicRooms.get(id);
    }

    public ClinicRoom getClinicRoomByDoctor(Doctor doctor) {
        if (doctor == null) return null;

        for (DoctorRoomAssociation association : doctorRoomAssociations.values()) {
            if (association.getDoctor().getId() == doctor.getId()) {
                return association.getClinicRoom();
            }
        }
        return null;
    }

    public List<ClinicRoom> getClinicRoomList() {
        return new ArrayList<>(clinicRooms.values());
    }

    public void removeClinicRoom(ClinicRoom clinicRoom) {
        clinicRooms.remove(clinicRoom.getId());
    }

    public void addClinicRoom(ClinicRoom clinicRoom) {
        clinicRooms.put(clinicRoom.getId(), clinicRoom);
    }

    public RegisterData getRegisterDataById(int id) {
        return registerDatas.get(id);
    }

    public List<RegisterData> getRegisterDataList() {
        return new ArrayList<>(registerDatas.values());
    }

    public void addRegisterData(RegisterData registerData) {
        registerDatas.put(registerData.getId(), registerData);
    }

    public void removeRegisterData(RegisterData registerData) {
        registerDatas.remove(registerData.getId());
    }

    public void addDoctorRoomAssociation(DoctorRoomAssociation association) {
        doctorRoomAssociations.put(association.getId(), association);
    }

    public RegisterStatus getRegisterStatusById(int id) {
        return registerStatuses.get(id);
    }

    public RegisterStatus getRegisterStatusByName(String name){
        for(RegisterStatus status : registerStatuses.values()){
            if(status.getName().equals(name)){
                return status;
            }
        }
        return null;
    }

    public List<RegisterStatus> getRegisterStatusList() {
        return new ArrayList<>(registerStatuses.values());
    }

    public void addRegisterStatus(RegisterStatus registerStatus) {
        registerStatuses.put(registerStatus.getId(), registerStatus);
    }
}
