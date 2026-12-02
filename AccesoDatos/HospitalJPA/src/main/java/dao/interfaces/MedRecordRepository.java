package dao.interfaces;

import dao.model.MedicalRecord;

import java.util.List;

public interface MedRecordRepository {
    List<MedicalRecord> getAllByPatientId(int patientId);
    int save(MedicalRecord medicalRecord);
    void update(MedicalRecord medicalRecord);
    void delete(int id);
}
