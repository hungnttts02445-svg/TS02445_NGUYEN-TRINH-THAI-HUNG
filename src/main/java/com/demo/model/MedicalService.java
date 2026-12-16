package com.demo.model;

public class MedicalService {
    private int id;
    private String code;
    private String name;
    private double fee;
    private int quota;
    private String department;

    public MedicalService() {
    }

    public MedicalService(int id, String code, String name, double fee, int quota, String department) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.fee = fee;
        this.quota = quota;
        this.department = department;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public int getQuota() {
        return quota;
    }

    public void setQuota(int quota) {
        this.quota = quota;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}
