package dao.repositories.JPA;

import common.JPAErrors;
import common.JPAUtil;
import dao.interfaces.DoctorRepository;
import dao.model.Doctor;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;

public class JPADoctorRepository implements DoctorRepository {

    @Inject
    public JPADoctorRepository() {
    }

    @Override
    public List<Doctor> getAll() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery("SELECT d FROM Doctor d ORDER BY d.doctorId", Doctor.class).getResultList();
        } catch (RuntimeException e) {
            throw JPAErrors.translate(e);
        }
    }
}
