package dao.repositories.JPA;

import common.JPAErrors;
import common.JPAUtil;
import dao.interfaces.CredentialRepository;
import dao.model.Credential;
import domain.exceptions.AppError;
import common.Constants;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

public class JPACredentialRepository implements CredentialRepository {

    @Inject
    public JPACredentialRepository() {
    }

    @Override
    public Credential getByUsername(String username) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery("SELECT c FROM Credential c WHERE c.username = :username", Credential.class)
                    .setParameter("username", username)
                    .getResultStream()
                    .findFirst()
                    .orElseThrow(() -> new AppError(Constants.APP_ERROR));
        } catch (AppError e) {
            throw e;
        } catch (RuntimeException e) {
            throw JPAErrors.translate(e);
        }
    }

    @Override
    public boolean authenticate(String username, String password) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            Long matches = em.createQuery(
                            "SELECT COUNT(c) FROM Credential c "
                                    + "WHERE c.username = :username AND c.password = :password",
                            Long.class)
                    .setParameter("username", username)
                    .setParameter("password", password)
                    .getSingleResult();
            return matches > 0;
        } catch (RuntimeException e) {
            throw JPAErrors.translate(e);
        }
    }
}
