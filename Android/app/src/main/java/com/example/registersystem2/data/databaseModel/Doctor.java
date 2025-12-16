package com.example.registersystem2.data.databaseModel;

/**
 * 醫生物件
 * Level 0
 */
public final class Doctor {
    private final int id;
    private String name;

    /**
     * 假建構子
     */
    public Doctor() {
        this.id = -1;
    }

    /**
     * 真建構子
     *
     * @param id   醫生id
     * @param name 醫生姓名
     */
    public Doctor(int id, String name) {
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
