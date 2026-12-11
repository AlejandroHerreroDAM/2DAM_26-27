package dao.repositories.JPA;

import dao.interfaces.PatientRepository;
import dao.model.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Log4j2
@ApplicationScoped
public class JPAPatientRepository implements PatientRepository {

    private final JPAUtil jpaUtil;

    @Inject
    public JPAPatientRepository(JPAUtil jpaUtil) {
        this.jpaUtil = jpaUtil;
    }

    @Override
    public List<Patient> getAll() {
        EntityManager em = jpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Patient p", Patient.class).getResultList();
        } finally {
            if (em != null) em.close();
        }
    }

    @Override
    public int save(Patient patient) {
        EntityManager em = jpaUtil.getEntityManager();
        EntityTransaction tx = null;

        try {
            tx = em.getTransaction();
            tx.begin();
            em.persist(patient);

            if (patient.getCredential() != null) {
                patient.getCredential().setPatient(patient);
                em.persist(patient.getCredential());
            }

            tx.commit();

        }catch (PersistenceException pe) {
            if (tx != null && tx.isActive()) tx.rollback();
            System.err.println("PersistenceException: " + pe.getMessage());
        }   catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            log.error("Undefined error", e);
        } finally {
            if (em != null) em.close();
        }

        return 0;
    }

    @Override
    public void update(Patient patient) {

    }

    @Override
    public void delete(int id, boolean confirmation) {

    }

    @Override
    public List<Appointment> getAppointmentsByPatient(int patientId) {
        EntityManager em = jpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT a FROM Appointment a WHERE a.patientId= :patientId", Appointment.class).getResultList();
        } finally {
            if (em != null) em.close();
        }

    }

    @Override
    public List<PatientPayment> getPaymentsByPatient(int patientId) {
        EntityManager em = jpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM PatientPayment p WHERE p.patientId= :patientId", PatientPayment.class).getResultList();
        } finally {
            if (em != null) em.close();
        }
    }

    @Override
    public void restore(Patient patient, List<MedicalRecord> records, List<Appointment> appointments, List<PatientPayment> payments) {

    }
}
