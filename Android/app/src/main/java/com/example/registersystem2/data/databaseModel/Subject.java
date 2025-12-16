package com.example.registersystem2.data.databaseModel;


/**
 * 科別物件
 * Level 0
 */
public final class Subject {
    private final int id;
    private String name;

    /**
     * 假建構子
     */
    public Subject(){
        this.id = -1;
    }

    /**
     * 真建構子
     * @param id 科別編號
     * @param name 科別名稱
     */
    public Subject(int id, String name) {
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
