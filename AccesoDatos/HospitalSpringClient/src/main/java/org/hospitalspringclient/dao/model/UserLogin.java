package org.hospitalspringclient.dao.model;

public class UserLogin {
    private int id;
    private String username;
    private String password;
    private int patientId;
    private int doctorId;

    public UserLogin() {
    }

    public UserLogin(int id, String username, String password, int patientId, int doctorId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.patientId = patientId;
        this.doctorId = doctorId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }
}
