package dao.repositories.JPA;

import common.JPAErrors;
import common.JPAUtil;
import dao.interfaces.MedRecordRepository;
import dao.model.Doctor;
import dao.model.MedicalRecord;
import dao.model.Patient;
import dao.model.PrescribedMedications;
import domain.exceptions.DatabaseError;
import domain.exceptions.ForeignKeyError;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public class JPAMedRecordRepository implements MedRecordRepository {

    @Inject
    public JPAMedRecordRepository() {
    }

    @Override
    public List<MedicalRecord> getAllByPatientId(int patientId) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT DISTINCT r FROM MedicalRecord r "
                                    + "LEFT JOIN FETCH r.prescribedMedications WHERE r.patient.id = :patientId "
                                    + "ORDER BY r.medicalRecordId",
                            MedicalRecord.class)
                    .setParameter("patientId", patientId)
                    .getResultList();
        } catch (RuntimeException e) {
            throw JPAErrors.translate(e);
        }
    }

    @Override
    public int save(MedicalRecord record) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        int patientId = record.getPatientId();
        int doctorId = record.getDoctorId();
        try {
            tx.begin();
            record.setPatient(em.getReference(Patient.class, patientId));
            record.setDoctor(em.getReference(Doctor.class, doctorId));
            if (record.getPrescribedMedications() != null) {
                for (PrescribedMedications medication : record.getPrescribedMedications()) {
                    medication.setMedicalRecord(record);
                    medication.setPrescriptionId(0);
                }
            }
            em.persist(record);
            tx.commit();
            return record.getMedicalRecordId();
        } catch (RuntimeException e) {
            rollback(tx);
            throw JPAErrors.translate(e);
        } finally {
            em.close();
        }
    }

    @Override
    public void update(MedicalRecord record) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            MedicalRecord existing = em.find(MedicalRecord.class, record.getMedicalRecordId());
            if (existing == null) {
                throw new DatabaseError("No medical record found with the given ID: "
                        + record.getMedicalRecordId());
            }
            existing.setPatient(em.getReference(Patient.class, record.getPatientId()));
            existing.setDoctor(em.getReference(Doctor.class, record.getDoctorId()));
            existing.setDiagnosis(record.getDiagnosis());
            existing.setAdmission_Date(record.getAdmission_Date());
            tx.commit();
        } catch (RuntimeException e) {
            rollback(tx);
            throw JPAErrors.translate(e);
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            MedicalRecord record = em.find(MedicalRecord.class, id);
            if (record == null) {
                throw new DatabaseError("No medical record found with the given ID: " + id);
            }
            em.remove(record);
            tx.commit();
        } catch (RuntimeException e) {
            rollback(tx);
            RuntimeException translated = JPAErrors.translate(e);
            if (translated instanceof domain.exceptions.ForeignKeyError foreignKeyError) {
                throw foreignKeyError;
            }
            throw translated;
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
