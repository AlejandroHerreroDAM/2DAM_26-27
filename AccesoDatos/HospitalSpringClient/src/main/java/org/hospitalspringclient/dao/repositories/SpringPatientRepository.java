package org.hospitalspringclient.dao.repositories;


import org.hospitalspringclient.dao.interfaces.PatientRepository;
import org.hospitalspringclient.dao.mapper.patientQueryMapper;
import org.hospitalspringclient.dao.model.Patient;
import org.hospitalspringclient.dao.model.UserLogin;
import org.hospitalspringclient.dao.repositories.common.SQLQueries;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Statement;
import java.util.List;

@Repository
public class SpringPatientRepository implements PatientRepository {

    private final patientQueryMapper patientMapper;
    private final JdbcClient jdbcClient;
    private final JdbcTemplate jdbcTemplate;

    public SpringPatientRepository(patientQueryMapper mapPatient, JdbcClient jdbcClient, JdbcTemplate jdbcTemplate) {
        this.patientMapper = mapPatient;
        this.jdbcClient = jdbcClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Patient> getAll() {
        return jdbcClient.sql(SQLQueries.GET_ALL_PATIENTS).query(patientMapper).list();
    }


    @Override
    @Transactional
    public int add(Patient patient, UserLogin userLogin) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(SQLQueries.ADD_PATIENT, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, patient.getName());
            statement.setDate(2, java.sql.Date.valueOf(patient.getBirthDate()));
            statement.setString(3, patient.getPhone());
            return statement;
        }, keyHolder);
        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("La base de datos no devolvió el identificador del paciente");
        }

        try {
            jdbcClient.sql(SQLQueries.INSERT_CREDENTIAL)
                    .param(userLogin.getUsername())
                    .param(userLogin.getPassword())
                    .param(generatedId.intValue())
                    .update();
            return generatedId.intValue();
        } catch (DataIntegrityViolationException ex) {
            throw new org.hospitalspringclient.domain.exceptions.DuplicatedUsernameException(
                    org.hospitalspringclient.common.Constants.DUPLICATED_USERNAME);
        }
    }

    @Override
    public void update(Patient patient) {
        jdbcClient.sql(SQLQueries.UPDATE_PATIENT)
                .param(patient.getName())
                .param(java.sql.Date.valueOf(patient.getBirthDate()))
                .param(patient.getPhone())
                .param(patient.getId())
                .update();
    }

    @Override
    @Transactional
    public void delete(int idDelete, boolean confirm) {
        if (confirm) {
            jdbcClient.sql(SQLQueries.DELETE_MEDRECORDS_PATIENT).param(idDelete).update();
            jdbcClient.sql(SQLQueries.DELETE_APPOINTMENTS_PATIENT).param(idDelete).update();
            jdbcClient.sql(SQLQueries.DELETE_PAYMENTS_PATIENT).param(idDelete).update();
        }
        jdbcClient.sql(SQLQueries.DELETE_CREDENTIALS_PATIENT).param(idDelete).update();
        try {
            int deleted = jdbcClient.sql(SQLQueries.DELETE_PATIENT).param(idDelete).update();
            if (deleted == 0) {
                throw new IllegalArgumentException("No existe el paciente con id " + idDelete);
            }
        } catch (DataIntegrityViolationException ex) {
            throw new org.hospitalspringclient.domain.exceptions.ForeignKeyException();
        }
    }

}
