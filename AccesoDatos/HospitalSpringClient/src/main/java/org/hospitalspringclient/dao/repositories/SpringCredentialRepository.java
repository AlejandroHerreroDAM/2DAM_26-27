package org.hospitalspringclient.dao.repositories;

import org.hospitalspringclient.common.Constants;
import org.hospitalspringclient.dao.interfaces.CredentialRepository;
import org.hospitalspringclient.dao.mapper.credentialQueryMapper;
import org.hospitalspringclient.dao.model.UserLogin;
import org.hospitalspringclient.dao.repositories.common.SQLQueries;
import org.hospitalspringclient.domain.exceptions.DatabaseError;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SpringCredentialRepository implements CredentialRepository {
    private final JdbcTemplate jdbcTemplate;
    private final credentialQueryMapper credentialMapper;

        public SpringCredentialRepository(JdbcTemplate jdbcTemplate, credentialQueryMapper credentialMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.credentialMapper = credentialMapper;
    }

    @Override
    public UserLogin get(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }

        try {
            return jdbcTemplate.query(
                    connection -> {
                        var statement = connection.prepareStatement(SQLQueries.GET_USER_BY_USERNAME);
                        statement.setString(1, username);
                        return statement;
                    },
                    credentialMapper::mapCredential
            );
        } catch (Exception ex) {
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
    }
}
