package dao.repositories.JPA;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class JPAUtil {

    private EntityManagerFactory emf;

    public JPAUtil() {
        emf = getEmf();
    }

    private EntityManagerFactory getEmf() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.user", requiredEnvironmentVariable("HOSPITAL_DB_USER"));
        properties.put("jakarta.persistence.jdbc.password", requiredEnvironmentVariable("HOSPITAL_DB_PASSWORD"));
        return Persistence.createEntityManagerFactory("unit3.hibernate", properties);
    }

    private String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Environment variable " + name + " must be set");
        }
        return value;
    }

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
}
