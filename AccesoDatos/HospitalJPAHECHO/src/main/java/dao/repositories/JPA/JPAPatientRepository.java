package dao.repositories.JPA;

import common.Constants;
import common.JPAErrors;
import common.JPAUtil;
import dao.interfaces.PatientRepository;
import dao.model.Appointment;
import dao.model.Doctor;
import dao.model.MedicalRecord;
import dao.model.Patient;
import dao.model.PatientPayment;
import domain.exceptions.DatabaseError;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public class JPAPatientRepository implements PatientRepository {

    @Inject
    public JPAPatientRepository() {
    }

    @Override
    public List<Patient> getAll() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT DISTINCT p FROM Patient p LEFT JOIN FETCH p.credential ORDER BY p.id",
                    Patient.class).getResultList();
        } catch (RuntimeException e) {
            throw JPAErrors.translate(e);
        }
    }

    @Override
    public int save(Patient patient) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (patient.getCredential() != null) {
                patient.setCredential(patient.getCredential());
                patient.getCredential().setUserId(0);
            }
            em.persist(patient);
            tx.commit();
            return patient.getId();
        } catch (RuntimeException e) {
            rollback(tx);
            throw JPAErrors.translate(e);
        } finally {
            em.close();
        }
    }

    @Override
    public void update(Patient patient) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Patient existing = em.find(Patient.class, patient.getId());
            if (existing == null) {
                throw new DatabaseError(Constants.NO_PATIENT_ERROR + patient.getId());
            }
            existing.setName(patient.getName());
            existing.setBirthDate(patient.getBirthDate());
            existing.setPhone(patient.getPhone());
            tx.commit();
        } catch (RuntimeException e) {
            rollback(tx);
            throw JPAErrors.translate(e);
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(int id, boolean confirmation) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Patient patient = em.find(Patient.class, id);
            if (patient == null) {
                throw new DatabaseError(Constants.NO_PATIENT_ERROR + id);
            }
            if (confirmation) {
                em.createQuery("DELETE FROM PrescribedMedications m WHERE m.medicalRecord.patient.id = :id")
                        .setParameter("id", id).executeUpdate();
                em.createQuery("DELETE FROM MedicalRecord r WHERE r.patient.id = :id")
                        .setParameter("id", id).executeUpdate();
            }
            em.createQuery("DELETE FROM Appointment a WHERE a.patient.id = :id")
                    .setParameter("id", id).executeUpdate();
            em.createQuery("DELETE FROM PatientPayment p WHERE p.patient.id = :id")
                    .setParameter("id", id).executeUpdate();
            em.remove(patient);
            tx.commit();
        } catch (RuntimeException e) {
            rollback(tx);
            throw JPAErrors.translate(e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Appointment> getAppointmentsByPatient(int patientId) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery("SELECT a FROM Appointment a WHERE a.patient.id = :id", Appointment.class)
                    .setParameter("id", patientId).getResultList();
        } catch (RuntimeException e) {
            throw JPAErrors.translate(e);
        }
    }

    @Override
    public List<PatientPayment> getPaymentsByPatient(int patientId) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery("SELECT p FROM PatientPayment p WHERE p.patient.id = :id", PatientPayment.class)
                    .setParameter("id", patientId).getResultList();
        } catch (RuntimeException e) {
            throw JPAErrors.translate(e);
        }
    }

    @Override
    public void restore(Patient patient, List<MedicalRecord> records, List<Appointment> appointments,
                        List<PatientPayment> payments) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(patient);
            for (MedicalRecord record : records) {
                record.setPatient(patient);
                record.setDoctor(em.getReference(Doctor.class, record.getDoctorId()));
                if (record.getPrescribedMedications() != null) {
                    record.getPrescribedMedications()
                            .forEach(medication -> medication.setMedicalRecord(record));
                }
                em.persist(record);
            }
            for (Appointment appointment : appointments) {
                appointment.setPatient(patient);
                appointment.setDoctor(em.getReference(Doctor.class, appointment.getDoctorId()));
                em.persist(appointment);
            }
            for (PatientPayment payment : payments) {
                payment.setPatient(patient);
                em.persist(payment);
            }
            tx.commit();
        } catch (RuntimeException e) {
            rollback(tx);
            throw JPAErrors.translate(e);
        } finally {
            em.close();
        }
    }

    private static void rollback(EntityTransaction tx) {
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
    }
}
