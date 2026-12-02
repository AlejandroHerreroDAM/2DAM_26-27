package dao.repositories.JDBC;

import common.Constants;
import dao.interfaces.DoctorRepository;
import dao.mappers.DoctorRowMapper;
import dao.model.Doctor;
import dao.repositories.common.SQLQueries;
import domain.exceptions.DatabaseError;
import jakarta.inject.Inject;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JDBCDoctorRepository implements DoctorRepository {

    private final DBConnectionPool db;
    private final DoctorRowMapper doctorRowMapper;

    @Inject
    public JDBCDoctorRepository(DBConnectionPool db, DoctorRowMapper doctorRowMapper) {
        this.db = db;
        this.doctorRowMapper = doctorRowMapper;
    }

    public List<Doctor> getAll(){
        List<Doctor> doctors = new ArrayList<>();
        try(Connection con = db.getConnection();
        Statement statement = con.createStatement()){
            ResultSet rs = statement.executeQuery(SQLQueries.GET_ALL_DOCTORS);
            while (rs.next()) {
                doctors.add(doctorRowMapper.mapRow(rs));
            }
        }catch (SQLException ex){
            Logger.getLogger(JDBCDoctorRepository.class.getName()).log(Level.SEVERE, null, ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }return doctors;
    }
}
