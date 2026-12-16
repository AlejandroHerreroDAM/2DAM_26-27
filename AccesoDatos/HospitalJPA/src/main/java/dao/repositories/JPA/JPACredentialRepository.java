package dao.repositories.JPA;

import common.Constants;
import dao.interfaces.CredentialRepository;
import dao.model.Credential;
import domain.exceptions.AppError;
import domain.exceptions.DatabaseError;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import lombok.extern.log4j.Log4j2;

@Log4j2
@ApplicationScoped
public class JPACredentialRepository implements CredentialRepository {

    private final JPAUtil jpaUtil;

    @Inject
    public JPACredentialRepository(JPAUtil jpaUtil) {
        this.jpaUtil = jpaUtil;
    }

    @Override
    public Credential getByUsername(String username) {
        EntityManager em = jpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Credential c WHERE c.username = :username",
                            Credential.class)
                    .setParameter("username", username)
                    .getResultStream()
                    .findFirst()
                    .orElseThrow(() -> new AppError(Constants.APP_ERROR));
        } catch (AppError e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("Could not retrieve credential by username", e);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        } finally {
            em.close();
        }
    }
}
