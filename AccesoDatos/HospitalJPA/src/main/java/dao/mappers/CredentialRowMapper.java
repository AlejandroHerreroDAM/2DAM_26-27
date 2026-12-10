package dao.mappers;

import dao.model.Credential;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CredentialRowMapper {
    public Credential mapRow(ResultSet rs) throws SQLException {
        Credential credential = new Credential();
        credential.setUserId(rs.getInt("user_id"));
        credential.setUsername(rs.getString("username"));
        credential.setPassword(rs.getString("password"));
        credential.setPatientId(rs.getInt("patient_id"));
        credential.setDoctorId(rs.getInt("doctor_id"));
        return credential;
    }
}