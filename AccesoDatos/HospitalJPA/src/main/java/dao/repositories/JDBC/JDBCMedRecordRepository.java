     package dao.repositories.JDBC;

import common.Constants;
import dao.interfaces.MedRecordRepository;
import dao.mappers.MedRecordRowMapper;
import dao.model.MedicalRecord;
import dao.model.PrescribedMedications;
import dao.repositories.common.SQLQueries;
import domain.exceptions.DatabaseError;
import domain.exceptions.ForeignKeyError;
import jakarta.inject.Inject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JDBCMedRecordRepository implements MedRecordRepository {

    private final DBConnectionPool db;
    private final MedRecordRowMapper medRecordRowMapper;

    @Inject
    public JDBCMedRecordRepository(DBConnectionPool db, MedRecordRowMapper medRecordRowMapper) {
        this.db = db;
        this.medRecordRowMapper = medRecordRowMapper;
    }

    public List<MedicalRecord> getAllByPatientId(int patientId) {
        List<MedicalRecord> records = new ArrayList<>();
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SQLQueries.GET_MEDICAL_RECORDS_BY_PATIENT)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            MedicalRecord currentRecord = null;
            while (rs.next()) {
                int recordId = rs.getInt("record_id");
                if (currentRecord == null || currentRecord.getMedicalRecordId() != recordId) {
                    currentRecord = medRecordRowMapper.mapRow(rs);
                    currentRecord.setPrescribedMedications(new ArrayList<>());
                    records.add(currentRecord);
                }
                String medName = rs.getString("medication_name");
                if (medName != null) {
                    PrescribedMedications med = new PrescribedMedications();
                    med.setMedicationName(medName);
                    med.setDosage(rs.getString("dosage"));
                    currentRecord.getPrescribedMedications().add(med);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCMedRecordRepository.class.getName()).log(Level.SEVERE, null, ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
        return records;
    }



    public int save(MedicalRecord medicalRecord) {
        int id = 0;
        try (Connection con = db.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(SQLQueries.INSERT_MEDICAL_RECORD, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement ps2 = con.prepareStatement(SQLQueries.INSERT_PRESCRIBED_MEDICATION)) {
                con.setAutoCommit(false);

                ps.setInt(1, medicalRecord.getPatientId());
                ps.setInt(2, medicalRecord.getDoctorId());
                ps.setString(3, medicalRecord.getDiagnosis());
                ps.setDate(4, Date.valueOf(medicalRecord.getAdmission_Date()));
                ps.executeUpdate();

                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    id = rs.getInt(1);
                }

                if (medicalRecord.getPrescribedMedications() != null) {
                    for (PrescribedMedications med : medicalRecord.getPrescribedMedications()) {
                        ps2.setInt(1, id);
                        ps2.setString(2, med.getMedicationName());
                        ps2.setString(3, med.getDosage());
                        ps2.addBatch();
                    }
                    ps2.executeBatch();
                }

                con.commit();
            } catch (SQLIntegrityConstraintViolationException ex) {
                con.rollback();
                throw new ForeignKeyError(Constants.DATABASE_ERROR);
            } catch (SQLException e) {
                Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, e);
                con.rollback();
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
        return id;
    }

    public void update(MedicalRecord medicalRecord) {
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(SQLQueries.UPDATE_MEDICAL_RECORD)) {
            ps.setInt(1, medicalRecord.getPatientId());
            ps.setInt(2, medicalRecord.getDoctorId());
            ps.setString(3, medicalRecord.getDiagnosis());
            ps.setDate(4, Date.valueOf(medicalRecord.getAdmission_Date()));
            ps.setInt(5, medicalRecord.getMedicalRecordId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(JDBCMedRecordRepository.class.getName()).log(Level.SEVERE, null, ex);
            throw new DatabaseError(Constants.DATABASE_ERROR);
        }
    }

    public void delete(int id) {
        try (Connection con = db.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(SQLQueries.DELETE_MEDICAL_RECORD);
                 PreparedStatement ps2 = con.prepareStatement(SQLQueries.DELETE_PRESCRIBED_MEDICATIONS_BY_RECORD)) {
                con.setAutoCommit(false);

                ps2.setInt(1, id);
                ps2.executeUpdate();

                ps.setInt(1, id);
                ps.executeUpdate();

                con.commit();
            } catch (SQLIntegrityConstraintViolationException ex) {
                con.rollback();
                throw new ForeignKeyError(Constants.DATABASE_ERROR);
            } catch (SQLException e) {
                Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, null, e);
                con.rollback();
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            Logger.getLogger(JDBCPatientRepository.class.getName()).log(Level.SEVERE, ex.getMessage(), ex);
        }
    }
}
