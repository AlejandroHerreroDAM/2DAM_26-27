package dao.repositories.JPA;

import common.Constants;
import dao.interfaces.PatientRepository;
import dao.model.*;
import domain.exceptions.DatabaseError;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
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
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            if (patient.getCredential() != null) {
                patient.getCredential().setPatient(patient);
            }
            em.persist(patient);
            tx.commit();
            return patient.getId();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            log.error("Could not save patient", e);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        } finally {
            if (em != null) em.close();
        }
    }

    @Override
    public void update(Patient patient) {
        EntityManager em = jpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Patient existingPatient = em.find(Patient.class, patient.getId());
            if (existingPatient == null) {
                throw new DatabaseError(Constants.NO_PATIENT_ERROR);
            }

            existingPatient.setName(patient.getName());
            existingPatient.setBirthDate(patient.getBirthDate());
            existingPatient.setPhone(patient.getPhone());

            if (patient.getCredential() != null) {
                Credential updatedCredential = patient.getCredential();
                Credential existingCredential = existingPatient.getCredential();
                if (existingCredential == null) {
                    updatedCredential.setPatient(existingPatient);
                    existingPatient.setCredential(updatedCredential);
                    em.persist(updatedCredential);
                } else {
                    existingCredential.setUsername(updatedCredential.getUsername());
                    existingCredential.setPassword(updatedCredential.getPassword());
                }
            }

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            log.error("Could not update patient", e);
            if (e instanceof DatabaseError databaseError) {
                throw databaseError;
            }
            throw new DatabaseError(Constants.DATABASE_ERROR, e);
        } finally {
            if (em != null) em.close();
        }
    }

    @Override
    public void delete(int id, boolean confirmation) {
        EntityManager em = jpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Patient patient = em.find(Patient.class, id);
            if (patient == null) {
                throw new DatabaseError(Constants.NO_PATIENT_ERROR);
            }

            Long medicalRecordCount = em.createQuery(
                            "SELECT COUNT(m) FROM MedicalRecord m WHERE m.patient.id = :patientId",
                            Long.class)
                    .setParameter("patientId", id)
                    .getSingleResult();

            if (medicalRecordCount > 0 && !confirmation) {
                tx.rollback();
                return;
            }

            em.remove(em.merge(patient));
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            log.error("Could not delete patient", e);
            if (e instanceof DatabaseError databaseError) {
                throw databaseError;
            }
            throw new DatabaseError(Constants.DATABASE_ERROR);
        } finally {
            em.close();
        }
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

}
