package org.hospitalspringclient.dao.mapper;


import org.hospitalspringclient.dao.model.MedicalRecords;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
@Component
public class medicalRecordsQueryMapper {
    public List<MedicalRecords> mapMedicalRecords(ResultSet rs) throws SQLException {

        List<MedicalRecords> medicalRecords = new ArrayList<>();
        while (rs.next()){
            MedicalRecords medicalRecord = new MedicalRecords();
            medicalRecord.setId(rs.getInt("record_id"));
            medicalRecord.setPatientId(rs.getInt("patient_id"));
            medicalRecord.setDoctorId(rs.getInt("doctor_id"));
            medicalRecord.setDiagnosis(rs.getString("diagnosis"));
            medicalRecord.setAddmisionDate(rs.getDate("admission_date").toLocalDate());
            medicalRecords.add(medicalRecord);
        }
        return medicalRecords;
    }
}
