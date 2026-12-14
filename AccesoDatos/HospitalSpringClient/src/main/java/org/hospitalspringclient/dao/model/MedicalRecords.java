package org.hospitalspringclient.dao.model;

import java.time.LocalDate;

public class MedicalRecords {
    private int id;
    private int patientId;
    private int doctorId;
    private String diagnosis;
    private LocalDate addmisionDate;

    public MedicalRecords() {
    }

    public MedicalRecords(int id, int patientId, int doctorId, String diagnosis, LocalDate addmisionDate) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.diagnosis = diagnosis;
        this.addmisionDate = addmisionDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public LocalDate getAddmisionDate() {
        return addmisionDate;
    }

    public void setAddmisionDate(LocalDate addmisionDate) {
        this.addmisionDate = addmisionDate;
    }
}
