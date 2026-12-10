package dao.mappers;

import dao.model.MedicalRecord;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MedRecordRowMapper {
    public MedicalRecord mapRow(ResultSet rs) throws SQLException {
        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setMedicalRecordId(rs.getInt("record_id"));
        medicalRecord.setPatientId(rs.getInt("patient_id"));
        medicalRecord.setDoctorId(rs.getInt("doctor_id"));
        medicalRecord.setDiagnosis(rs.getString("diagnosis"));
        medicalRecord.setAdmission_Date(rs.getDate("admission_date").toLocalDate());
        return medicalRecord;
    }
}
