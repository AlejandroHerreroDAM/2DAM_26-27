package dao.repositories.JPA;

import dao.interfaces.DoctorRepository;
import dao.model.Doctor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;

@ApplicationScoped
public class JPADoctorRepository implements DoctorRepository {

    private final JPAUtil jpaUtil;

    @Inject
    public JPADoctorRepository(JPAUtil jpaUtil) {
        this.jpaUtil = jpaUtil;
    }

    @Override
    public List<Doctor> getAll() {
        EntityManager em = jpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT d FROM Doctor d", Doctor.class).getResultList();
        } finally {
            if (em != null) em.close();
        }
    }

}