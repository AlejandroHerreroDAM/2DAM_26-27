package dao.repositories.JPA;

import dao.interfaces.PatientRepository;
import dao.model.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;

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
            return em.createQuery("SELECT d FROM Patient d", Patient.class).getResultList();
        } finally {
            if (em != null) em.close();
        }
    }

    @Override
    public int save(Patient patient) {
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
