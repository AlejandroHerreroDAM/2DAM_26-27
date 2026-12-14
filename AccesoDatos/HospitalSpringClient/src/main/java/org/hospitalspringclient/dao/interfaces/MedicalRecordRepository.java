package org.hospitalspringclient.dao.interfaces;



import org.hospitalspringclient.dao.model.MedicalRecords;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecords, Integer> {

    List<MedicalRecords> getAllById(int PatientId);

    int add(MedicalRecords medicalRecords);

    void update(MedicalRecords medicalRecords);

    void delete(int idDelete);
}
