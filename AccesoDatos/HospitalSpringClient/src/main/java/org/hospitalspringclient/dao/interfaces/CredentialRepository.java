package org.hospitalspringclient.dao.interfaces;


import org.hospitalspringclient.dao.model.UserLogin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CredentialRepository extends JpaRepository<UserLogin, Integer> {

    UserLogin get(String username);
}