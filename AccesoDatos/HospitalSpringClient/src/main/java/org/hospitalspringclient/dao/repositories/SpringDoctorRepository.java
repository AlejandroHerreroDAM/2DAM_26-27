package org.hospitalspringclient.dao.repositories;

import org.hospitalspringclient.dao.interfaces.DoctorRepository;
import org.hospitalspringclient.dao.mapper.doctorQueryMapper;
import org.hospitalspringclient.dao.model.Doctor;
import org.hospitalspringclient.dao.repositories.common.SQLQueries;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SpringDoctorRepository implements DoctorRepository {
    private final JdbcTemplate jdbcTemplate;
    private final doctorQueryMapper doctorMapper;

    public SpringDoctorRepository(JdbcTemplate jdbcTemplate, doctorQueryMapper doctorMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.doctorMapper = doctorMapper;
    }

    @Override
    public List<Doctor> getAll() {
        return jdbcTemplate.query(SQLQueries.GET_ALL_DOCTORS, doctorMapper::mapDoctor);
    }
}
