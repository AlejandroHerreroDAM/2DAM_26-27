package org.hospitalspringclient.dao.interfaces;

import org.hospitalspringclient.dao.model.Patient;
import org.hospitalspringclient.dao.model.Credential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Integer> {

    List<Patient> getAll();

    int add(Patient patient, Credential credential);

    void update(Patient patientDatabase);

    void delete(int idDelete, boolean confirm);
}
