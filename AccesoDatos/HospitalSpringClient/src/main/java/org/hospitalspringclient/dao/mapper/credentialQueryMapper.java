package org.hospitalspringclient.dao.mapper;


import org.hospitalspringclient.dao.model.UserLogin;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
@Component
public class credentialQueryMapper {

    public UserLogin mapCredential(ResultSet rs) throws SQLException {
        if (rs.next()) {
            UserLogin credential = new UserLogin();
            credential.setPassword(rs.getString("password"));
            return credential;
        }
        return null;
    }
}
