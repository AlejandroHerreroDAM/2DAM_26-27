package ui;

import common.Constants;
import domain.exceptions.AppError;
import domain.exceptions.DatabaseError;
import domain.model.CredentialDTO;
import domain.service.CredentialService;
import jakarta.inject.Inject;

import java.util.logging.Level;
import java.util.logging.Logger;

public class CredentialUI {
    private final CredentialService credentialService;

    @Inject
    public CredentialUI(CredentialService credentialService) {
        this.credentialService = credentialService;
    }

    public CredentialDTO getByUsername(String username) {
        try {
            return credentialService.getByUsername(username);
        } catch (DatabaseError dbe) {
            Logger.getLogger(CredentialUI.class.getName()).log(Level.SEVERE, null, dbe);
            return null;
        } catch (Exception e) {
            Logger.getLogger(CredentialUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }

    public boolean authenticate(String username, String password) {
        try {
            return credentialService.authenticate(username, password);
        } catch (DatabaseError dbe) {
            Logger.getLogger(CredentialUI.class.getName()).log(Level.SEVERE, null, dbe);
            throw new AppError(Constants.APP_ERROR);
        } catch (Exception e) {
            Logger.getLogger(CredentialUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }
}
