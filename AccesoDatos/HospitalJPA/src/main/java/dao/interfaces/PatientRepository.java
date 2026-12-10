package dao.interfaces;

import dao.model.Appointment;
import dao.model.MedicalRecord;
import dao.model.Patient;
import dao.model.PatientPayment;

import java.util.List;

public interface PatientRepository {
    List<Patient> getAll();
    int save(Patient patient);
    void update(Patient patient);
    void delete(int id,boolean confirmation);
    List<Appointment> getAppointmentsByPatient(int patientId);
    List<PatientPayment> getPaymentsByPatient(int patientId);
    void restore(Patient patient, List<MedicalRecord> records, List<Appointment> appointments, List<PatientPayment> payments);
}
