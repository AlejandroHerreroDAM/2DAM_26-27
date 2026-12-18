package org.hospitalspringclient.dao.interfaces;


import org.hospitalspringclient.dao.model.Credential;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CredentialRepository extends JpaRepository<Credential, Integer> {

    Credential findByUsername(String username);
}