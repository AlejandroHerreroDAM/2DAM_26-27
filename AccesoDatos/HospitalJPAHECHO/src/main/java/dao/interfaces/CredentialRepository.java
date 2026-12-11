package dao.interfaces;

import dao.model.Credential;

public interface CredentialRepository {
    Credential getByUsername(String username);
    boolean authenticate(String username, String password);
}
