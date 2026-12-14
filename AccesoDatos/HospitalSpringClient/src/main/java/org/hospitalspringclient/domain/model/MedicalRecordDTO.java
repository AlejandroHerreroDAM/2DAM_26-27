package org.hospitalspringclient.domain.model;

public class MedicalRecordDTO {

    private int id;
    private String description;
    private String date;
    private int idPatient;
    private int idDoctor;

    public MedicalRecordDTO() {
    }

    public MedicalRecordDTO(int id, String description, String date, int idPatient, int idDoctor) {
        this.id = id;
        this.description = description;
        this.date = date;
        this.idPatient = idPatient;
        this.idDoctor = idDoctor;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getIdPatient() {
        return idPatient;
    }

    public void setIdPatient(int idPatient) {
        this.idPatient = idPatient;
    }

    public int getIdDoctor() {
        return idDoctor;
    }

    public void setIdDoctor(int idDoctor) {
        this.idDoctor = idDoctor;
    }
}
