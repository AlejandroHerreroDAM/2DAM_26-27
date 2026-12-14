package org.hospitalspringclient.domain.model;

public class DoctorDTO {
    private int id;
    private String name;
    private String specialization;
    private String phone;
    private String userName;
    private String password;

    public DoctorDTO() {
    }

    public DoctorDTO(int id, String name, String specialization, String phone, String userName, String password) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.phone = phone;
        this.userName = userName;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
