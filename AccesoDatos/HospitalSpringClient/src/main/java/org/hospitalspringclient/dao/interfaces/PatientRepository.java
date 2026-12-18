package org.hospitalspringclient.dao.interfaces;

import org.springframework.data.jpa.repository.JpaRepository;
import org.hospitalspringclient.dao.model.Patient;

public interface PatientRepository extends JpaRepository<Patient, Integer> {
}
