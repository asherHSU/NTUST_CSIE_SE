package com.example.registersystem2.data.databaseModel;

import java.time.LocalDate;

/**
 * 病患物件
 * Level 0
 */
public final class Patient {
    private static final String HUMAN_ID_FORMAT = "[A-Za-z]\\d{9}";
    private final int id;
    private String name;
    private LocalDate birthday;
    private String gender;
    private String humanId;

    /**
     * 假建構子
     */
    public Patient(){
        this.id = -1;
    }

    /**
     * 真建構子
     * @param id 病患id
     * @param name 病患姓名
     * @param birthday 病患生日
     * @param gender 病患性別
     * @param humanId 病患身分證字號
     */
    public Patient(int id, String name, LocalDate birthday, String gender, String humanId) {
        this.id = id;
        this.name = name;
        this.birthday = birthday;
        this.gender = gender;
        this.humanId = humanId;
    }

    public int getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public String getMaskedName() {
        char[] chars = this.name.toCharArray();
        if (chars.length > 1)
            chars[1] = '＊';
        return String.valueOf(chars);
    }

    public LocalDate getBirthday() {
        return this.birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public void setBirthday(int year, int month, int day) {
        this.birthday = LocalDate.of(year, month, day);
    }


    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setHumanId(String humanId) {
        this.humanId = humanId;
    }

    public String getGender() {
        return this.gender;
    }

    public String getHumanId() {
        return this.humanId;
    }

    public String getMaskedHumanId() {
        char[] chars = this.humanId.toCharArray();
        for (int i = 4; i < 7; i++)
            chars[i] = '*';
        return String.valueOf(chars);
    }

    /**
     * 檢查身分證字號是否符合格式
     * @param humanId 身分證字號
     * @return 是否符合格式
     */
    public static boolean isHumanIdValid(String humanId) {
        return humanId.matches(HUMAN_ID_FORMAT);
    }
}
