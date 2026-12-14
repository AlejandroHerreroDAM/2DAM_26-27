package org.hospitalspringclient.dao.interfaces;

import org.hospitalspringclient.dao.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicationsRepository extends JpaRepository<Patient, Integer> {

    List<String> getAll();

}
