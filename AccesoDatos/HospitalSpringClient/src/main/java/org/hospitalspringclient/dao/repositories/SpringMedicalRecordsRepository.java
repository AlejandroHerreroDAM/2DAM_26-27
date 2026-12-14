package org.hospitalspringclient.dao.repositories;


import org.hospitalspringclient.dao.interfaces.MedicalRecordRepository;
import org.hospitalspringclient.dao.mapper.medicalRecordsQueryMapper;
import org.hospitalspringclient.dao.model.MedicalRecords;
import org.hospitalspringclient.dao.repositories.common.SQLQueries;
import org.hospitalspringclient.domain.exceptions.DatabaseError;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class SpringMedicalRecordsRepository implements MedicalRecordRepository {


    private final medicalRecordsQueryMapper medicalRecordMapper;
    private final JdbcTemplate jdbcTemplate;

    public SpringMedicalRecordsRepository(JdbcTemplate jdbcTemplate, medicalRecordsQueryMapper medicalRecordMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.medicalRecordMapper = medicalRecordMapper;
    }


    @Override
    public List<MedicalRecords> getAllById(int PatientId) {
        try {
            return jdbcTemplate.query(
                    connection -> {
                        var statement = connection.prepareStatement(SQLQueries.GET_MEDRECORDS_BY_PATIENT);
                        statement.setInt(1, PatientId);
                        return statement;
                    },
                    medicalRecordMapper::mapMedicalRecords
            );
        } catch (Exception ex) {
            throw new DatabaseError(org.hospitalspringclient.common.Constants.DATABASE_ERROR);
        }
    }

    @Override
    public int add(MedicalRecords medicalRecords) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        try {
            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement(SQLQueries.ADD_MEDRECORD, Statement.RETURN_GENERATED_KEYS);
                setRecordParameters(statement, medicalRecords, false);
                return statement;
            }, keyHolder);
        } catch (Exception ex) {
            throw new DatabaseError(org.hospitalspringclient.common.Constants.DATABASE_ERROR);
        }
        Number id = keyHolder.getKey();
        if (id == null) {
            throw new DatabaseError(org.hospitalspringclient.common.Constants.DATABASE_ERROR);
        }
        return id.intValue();
    }

    @Override
    public void update(MedicalRecords medicalRecords) {
        try {
            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement(SQLQueries.UPDATE_MEDRECORD);
                setRecordParameters(statement, medicalRecords, true);
                return statement;
            });
        } catch (Exception ex) {
            throw new DatabaseError(org.hospitalspringclient.common.Constants.DATABASE_ERROR);
        }
    }

    @Override
    @Transactional
    public void delete(int idDelete) {
        try {
            jdbcTemplate.update(SQLQueries.DELETE_MEDRECORD, idDelete);
        } catch (Exception ex) {
            throw new DatabaseError(org.hospitalspringclient.common.Constants.DATABASE_ERROR);
        }
    }

    private void setRecordParameters(java.sql.PreparedStatement statement,
                                     MedicalRecords medicalRecord,
                                     boolean includeId) throws SQLException {
        statement.setInt(1, medicalRecord.getPatientId());
        statement.setInt(2, medicalRecord.getDoctorId());
        statement.setString(3, medicalRecord.getDiagnosis());
        statement.setDate(4, Date.valueOf(medicalRecord.getAddmisionDate()));
        if (includeId) {
            statement.setInt(5, medicalRecord.getId());
        }
    }

}
