package dao.repositories.JDBC;

import common.Constants;
import dao.interfaces.CredentialRepository;
import dao.mappers.CredentialRowMapper;
import dao.model.Credential;
import dao.repositories.common.SQLQueries;
import domain.exceptions.AppError;
import domain.exceptions.DatabaseError;
import jakarta.inject.Inject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JDBCCredentialRepository implements CredentialRepository {

    private final DBConnectionPool db;
    private final CredentialRowMapper credentialRowMapper;

    @Inject
    public JDBCCredentialRepository(DBConnectionPool db, CredentialRowMapper credentialRowMapper) {
        this.db = db;
        this.credentialRowMapper = credentialRowMapper;
    }

    public Credential getByUsername(String username) {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SQLQueries.GET_CREDENTIAL_BY_USERNAME)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return credentialRowMapper.mapRow(rs);
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCCredentialRepository.class.getName()).log(Level.SEVERE, null, ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
        throw new AppError(Constants.APP_ERROR);
    }

}
