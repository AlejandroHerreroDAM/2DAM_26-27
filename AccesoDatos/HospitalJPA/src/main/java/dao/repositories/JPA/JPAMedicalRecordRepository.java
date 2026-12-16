package dao.repositories.JPA;

import common.Constants;
import dao.interfaces.MedRecordRepository;
import dao.model.MedicalRecord;
import dao.model.Patient;
import domain.exceptions.DatabaseError;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import lombok.extern.log4j.Log4j2;
import org.hibernate.Hibernate;

import java.util.ArrayList;
import java.util.List;

@Log4j2
@ApplicationScoped
public class JPAMedicalRecordRepository implements MedRecordRepository {

    private final JPAUtil jpaUtil;

    @Inject
    public JPAMedicalRecordRepository(JPAUtil jpaUtil) {
        this.jpaUtil = jpaUtil;
    }

    @Override
    public List<MedicalRecord> getAllByPatientId(int patientId) {
        EntityManager em = jpaUtil.getEntityManager();
        try {
            List<MedicalRecord> records = em.createQuery(
                            "SELECT m FROM MedicalRecord m WHERE m.patient.id = :patientId", MedicalRecord.class)
                    .setParameter("patientId", patientId)
                    .getResultList();

            records.forEach(record ->
                    Hibernate.initialize(record.getPrescribedMedications()));

            return records;
        } finally {
            if (em != null) em.close();
        }
    }

    @Override
    public int save(MedicalRecord medicalRecord) {
        EntityManager em = jpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            medicalRecord.setPatient(
                    em.getReference(Patient.class, medicalRecord.getPatient().getId())
            );
            if (medicalRecord.getPrescribedMedications() != null) {
                medicalRecord.getPrescribedMedications()
                        .forEach(medication -> medication.setRecord(medicalRecord));
            }
            em.persist(medicalRecord);
            tx.commit();
            return medicalRecord.getMedicalRecordId();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            log.error("Could not save medical record", e);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        } finally {
            em.close();
        }
    }

    @Override
    public void update(MedicalRecord medicalRecord) {
        EntityManager em = jpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            MedicalRecord existingRecord = em.find(
                    MedicalRecord.class,
                    medicalRecord.getMedicalRecordId()
            );
            if (existingRecord == null) {
                throw new DatabaseError(Constants.DATABASE_ERROR);
            }

            existingRecord.setDiagnosis(medicalRecord.getDiagnosis());
            existingRecord.setAdmission_Date(medicalRecord.getAdmission_Date());

            if (medicalRecord.getPrescribedMedications() != null) {
                if (existingRecord.getPrescribedMedications() == null) {
                    existingRecord.setPrescribedMedications(new ArrayList<>());
                } else {
                    existingRecord.getPrescribedMedications().clear();
                }
                medicalRecord.getPrescribedMedications().forEach(medication -> {
                    medication.setRecord(existingRecord);
                    existingRecord.getPrescribedMedications().add(medication);
                });
            }

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            log.error("Could not update medical record", e);
            if (e instanceof DatabaseError databaseError) {
                throw databaseError;
            }
            throw new DatabaseError(Constants.DATABASE_ERROR, e);
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(int id) {
        EntityManager em = jpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            MedicalRecord medicalRecord = em.find(MedicalRecord.class, id);
            if (medicalRecord != null) {
                em.remove(em.merge(medicalRecord));
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            log.error("Could not delete medical record", e);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        } finally {
            em.close();
        }
    }


}