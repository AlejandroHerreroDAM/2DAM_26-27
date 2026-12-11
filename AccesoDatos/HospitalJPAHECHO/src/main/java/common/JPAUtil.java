package common;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class JPAUtil {
    private static volatile EntityManagerFactory entityManagerFactory;

    private JPAUtil() {
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static synchronized void close() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
            entityManagerFactory = null;
        }
    }

    private static EntityManagerFactory getEntityManagerFactory() {
        EntityManagerFactory factory = entityManagerFactory;
        if (factory == null || !factory.isOpen()) {
            synchronized (JPAUtil.class) {
                factory = entityManagerFactory;
                if (factory == null || !factory.isOpen()) {
                    entityManagerFactory = factory = Persistence.createEntityManagerFactory(
                            "HospitalPU", databaseProperties());
                }
            }
        }
        return factory;
    }

    private static Properties databaseProperties() {
        Properties database = new Properties();
        try (InputStream input = JPAUtil.class.getResourceAsStream("/mysql-properties.xml")) {
            if (input == null) {
                throw new IllegalStateException("mysql-properties.xml was not found on the classpath.");
            }
            database.loadFromXML(input);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load database configuration.", e);
        }

        Properties jpa = new Properties();
        jpa.setProperty("jakarta.persistence.jdbc.url", database.getProperty("urlDB"));
        jpa.setProperty("jakarta.persistence.jdbc.user", database.getProperty("user_name"));
        jpa.setProperty("jakarta.persistence.jdbc.password", database.getProperty("password"));
        return jpa;
    }
}
