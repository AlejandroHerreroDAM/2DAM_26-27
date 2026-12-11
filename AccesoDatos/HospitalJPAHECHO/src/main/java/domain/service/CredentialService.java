package domain.service;

import dao.interfaces.CredentialRepository;
import dao.model.Credential;
import domain.model.CredentialDTO;
import jakarta.inject.Inject;

public class CredentialService {
    private final CredentialRepository credentialRepository;

    @Inject
    public CredentialService(CredentialRepository credentialRepository) {
        this.credentialRepository = credentialRepository;
    }

    public CredentialDTO getByUsername(String username) {
        Credential credential = credentialRepository.getByUsername(username);
        return new CredentialDTO(credential.getUsername(), credential.getPassword());
    }

    public boolean authenticate(String username, String password) {
        return credentialRepository.authenticate(username, password);
    }
}
