package dao.mappers;

import dao.model.Doctor;

import java.sql.ResultSet;
import java.sql.SQLException;

public class DoctorRowMapper {
    public Doctor mapRow(ResultSet rs)throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setDoctorId(rs.getInt("doctor_id"));
        doctor.setName(rs.getString("name"));
        doctor.setSpecialization(rs.getString("specialization"));
        doctor.setPhone(rs.getString("phone"));
        return doctor;
    }
}
