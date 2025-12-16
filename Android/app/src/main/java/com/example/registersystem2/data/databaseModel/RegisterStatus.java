package com.example.registersystem2.data.databaseModel;


/**
 * 掛號狀態物件
 * Level 0
 */
public final class RegisterStatus {
    private final int id;
    private String name;

    /**
     * 假建構子
     */
    public RegisterStatus(){
        this.id = -1;
    }

    /**
     * 真建構子
     * @param id 狀態id
     * @param name 狀態文字
     */
    public RegisterStatus(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
