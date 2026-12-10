package dao.repositories.JPA;

import dao.interfaces.DoctorRepository;
import dao.interfaces.MedRecordRepository;
import dao.model.Doctor;
import dao.model.MedicalRecord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;

import java.util.List;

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
                            "SELECT m FROM MedicalRecord m WHERE m.patientId = :patientId", MedicalRecord.class)
                    .setParameter("patientId", patientId)
                    .getResultList();


            //??????????????
            records.forEach(record ->
                    Hibernate.initialize(record.getPrescribedMedications()));

            return records;
        } finally {
            if (em != null) em.close();
        }
    }

    @Override
    public int save(MedicalRecord medicalRecord) {
        return 0;
    }

    @Override
    public void update(MedicalRecord medicalRecord) {

    }

    @Override
    public void delete(int id) {

    }


}