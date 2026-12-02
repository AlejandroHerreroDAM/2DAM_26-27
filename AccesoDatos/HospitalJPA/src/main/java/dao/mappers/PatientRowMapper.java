package dao.mappers;

import dao.model.Patient;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PatientRowMapper {
    public Patient mapRow(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getInt("patient_id"));
        patient.setName(rs.getString("name"));
        patient.setBirthDate(rs.getDate("date_of_birth").toLocalDate());
        patient.setPhone(rs.getString("phone"));
        return patient;
    }
}
