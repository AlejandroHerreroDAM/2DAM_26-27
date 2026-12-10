package dao.repositories.JDBC;

import common.Constants;
import dao.interfaces.PatientRepository;
import dao.mappers.PatientRowMapper;
import dao.model.Appointment;
import dao.model.Credential;
import dao.model.MedicalRecord;
import dao.model.Patient;
import dao.model.PatientPayment;
import dao.model.PrescribedMedications;
import dao.repositories.common.SQLQueries;
import domain.exceptions.DatabaseError;
import domain.exceptions.DuplicatedUsernameError;
import domain.exceptions.ForeignKeyError;
import jakarta.inject.Inject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JDBCPatientRepository implements PatientRepository {

    private final DBConnectionPool db;
    private final PatientRowMapper patientRowMapper;

    @Inject
    public JDBCPatientRepository(DBConnectionPool db, PatientRowMapper patientRowMapper) {
        this.db = db;
        this.patientRowMapper = patientRowMapper;
    }

    public List<Patient> getAll() {
        List<Patient> patients = new ArrayList<>();
        try (Connection con = db.getConnection();
             Statement statement = con.createStatement()) {
            ResultSet rs = statement.executeQuery(SQLQueries.GET_ALL_PATIENTS);
            while (rs.next()) {
                Patient patient = patientRowMapper.mapRow(rs);
                String username = rs.getString("username");
                if (username != null) {
                    Credential credential = new Credential(
                            rs.getInt("user_id"),
                            username,
                            rs.getString("password"),
                            patient.getId(),
                            0
                    );
                    patient.setCredential(credential);
                }
                patients.add(patient);
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
        return patients;
    }

    public int save(Patient patient) {
        int id = 0;

        try (Connection con = db.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(SQLQueries.INSERT_PATIENT_WITH_AUTO_ID, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement ps2 = con.prepareStatement(SQLQueries.INSERT_CREDENTIAL)) {

                con.setAutoCommit(false);

                ps.setString(1, patient.getName());
                ps.setObject(2, patient.getBirthDate());
                ps.setString(3, patient.getPhone());
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();

                if (rs.next()) {
                    id = rs.getInt(1);
                    patient.setId(id);
                }

                if (patient.getCredential() != null) {
                    ps2.setString(1, patient.getCredential().getUsername());
                    ps2.setString(2, patient.getCredential().getPassword());
                    ps2.setInt(3, id);
                    ps2.executeUpdate();
                }

                con.commit();

            } catch (SQLIntegrityConstraintViolationException ex) {
                con.rollback();
                throw new DuplicatedUsernameError(Constants.DUPLICATED_USERNAME_ERROR);
            } catch (SQLException e) {
                Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, e);
                con.rollback();
                throw new DatabaseError(Constants.DATABASE_ERROR);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
        return id;
    }

    public void delete(int id, boolean confirmation) {
        try (Connection con = db.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (confirmation) {
                    try (PreparedStatement statementMeds = con.prepareStatement(SQLQueries.DELETE_MEDICATIONS_PATIENT);
                         PreparedStatement statementRecords = con.prepareStatement(SQLQueries.DELETE_MEDRECORDS_PATIENT)) {
                        statementMeds.setInt(1, id);
                        statementMeds.executeUpdate();

                        statementRecords.setInt(1, id);
                        statementRecords.executeUpdate();
                    }
                }

                try (PreparedStatement statement3 = con.prepareStatement(SQLQueries.DELETE_PAYMENTS_PATIENT);
                     PreparedStatement statement4 = con.prepareStatement(SQLQueries.DELETE_APPOINTMENTS_PATIENT);
                     PreparedStatement statement2 = con.prepareStatement(SQLQueries.DELETE_CREDENTIALS_BY_PATIENT);
                     PreparedStatement statement = con.prepareStatement(SQLQueries.DELETE_PATIENT)) {

                    statement3.setInt(1, id);
                    statement3.executeUpdate();

                    statement4.setInt(1, id);
                    statement4.executeUpdate();

                    statement2.setInt(1, id);
                    statement2.executeUpdate();

                    statement.setInt(1, id);
                    if (statement.executeUpdate() == 0) {
                        throw new DatabaseError(Constants.NO_PATIENT_ERROR + id);
                    }
                }
                con.commit();
            } catch (SQLIntegrityConstraintViolationException ex) {
                con.rollback();
                throw new ForeignKeyError(Constants.DATABASE_ERROR);
            } catch (SQLException e) {
                Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, e);
                con.rollback();
                throw new DatabaseError(Constants.DATABASE_ERROR);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
    }


    public void update(Patient patient) {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SQLQueries.UPDATE_PATIENT)) {
            ps.setString(1, patient.getName());
            ps.setDate(2, Date.valueOf(patient.getBirthDate()));
            ps.setString(3, patient.getPhone());
            ps.setInt(4, patient.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) {
        List<Appointment> appointments = new ArrayList<>();
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SQLQueries.GET_APPOINTMENTS_BY_PATIENT)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                appointments.add(new Appointment(
                        rs.getInt("appointment_id"),
                        rs.getInt("patient_id"),
                        rs.getInt("doctor_id"),
                        rs.getTimestamp("appointment_date").toLocalDateTime()));
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
        return appointments;
    }

    public List<PatientPayment> getPaymentsByPatient(int patientId) {
        List<PatientPayment> payments = new ArrayList<>();
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SQLQueries.GET_PAYMENTS_BY_PATIENT)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                payments.add(new PatientPayment(
                        rs.getInt("payment_id"),
                        rs.getInt("patient_id"),
                        rs.getBigDecimal("amount"),
                        rs.getDate("payment_date").toLocalDate()));
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
        return payments;
    }

    public void restore(Patient patient, List<MedicalRecord> records, List<Appointment> appointments, List<PatientPayment> payments) {
        try (Connection con = db.getConnection()) {
            try (PreparedStatement psPatient = con.prepareStatement(SQLQueries.INSERT_PATIENT_WITH_ID);
                 PreparedStatement psRecord = con.prepareStatement(SQLQueries.INSERT_MEDICAL_RECORD, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psMed = con.prepareStatement(SQLQueries.INSERT_PRESCRIBED_MEDICATION);
                 PreparedStatement psApp = con.prepareStatement(SQLQueries.INSERT_APPOINTMENT);
                 PreparedStatement psPay = con.prepareStatement(SQLQueries.INSERT_PAYMENT)) {

                con.setAutoCommit(false);

                psPatient.setInt(1, patient.getId());
                psPatient.setString(2, patient.getName());
                psPatient.setDate(3, Date.valueOf(patient.getBirthDate()));
                psPatient.setString(4, patient.getPhone());
                psPatient.executeUpdate();

                for (MedicalRecord record : records) {
                    psRecord.setInt(1, patient.getId());
                    psRecord.setInt(2, record.getDoctorId());
                    psRecord.setString(3, record.getDiagnosis());
                    psRecord.setDate(4, Date.valueOf(record.getAdmission_Date()));
                    psRecord.executeUpdate();

                    ResultSet rs = psRecord.getGeneratedKeys();
                    if (rs.next() && record.getPrescribedMedications() != null) {
                        int recordId = rs.getInt(1);
                        for (PrescribedMedications med : record.getPrescribedMedications()) {
                            psMed.setInt(1, recordId);
                            psMed.setString(2, med.getMedicationName());
                            psMed.setString(3, med.getDosage());
                            psMed.addBatch();
                        }
                        psMed.executeBatch();
                    }
                }

                for (Appointment appointment : appointments) {
                    psApp.setInt(1, patient.getId());
                    psApp.setInt(2, appointment.getDoctorId());
                    psApp.setTimestamp(3, Timestamp.valueOf(appointment.getAppointmentDate()));
                    psApp.addBatch();
                }
                psApp.executeBatch();

                for (PatientPayment payment : payments) {
                    psPay.setInt(1, patient.getId());
                    psPay.setBigDecimal(2, payment.getAmount());
                    psPay.setDate(3, Date.valueOf(payment.getPaymentDate()));
                    psPay.addBatch();
                }
                psPay.executeBatch();

                con.commit();

            } catch (SQLException e) {
                Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, e);
                con.rollback();
                throw new DatabaseError(Constants.DATABASE_ERROR);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
    }
}
