package org.hospitalspringclient.dao.interfaces;



import org.hospitalspringclient.dao.model.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Integer> {

    List<MedicalRecord> findAllByPatient_Id(int patientId);
}
