package ui;

import common.Constants;
import domain.exceptions.AppError;
import domain.exceptions.DatabaseError;
import domain.model.MedRecordDTO;
import domain.service.MedRecordService;
import jakarta.inject.Inject;

import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MedlRecordUI {
    private final MedRecordService medRecordService;

    @Inject
    public MedlRecordUI(MedRecordService medRecordService) {
        this.medRecordService = medRecordService;
    }

    public List<MedRecordDTO> getAllRecordsByPatientID(int patientId) {
        try {
            return medRecordService.getAllRecordsByPatientID(patientId);
        } catch (DatabaseError dbe) {
            Logger.getLogger(MedlRecordUI.class.getName()).log(Level.SEVERE, null, dbe);
            return Collections.emptyList();
        } catch (Exception e) {
            Logger.getLogger(MedlRecordUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }

    public int addMedicalRecord(MedRecordDTO medRecordDTO) {
        try {
            return medRecordService.addMedicalRecord(medRecordDTO);
        } catch (DatabaseError dbe) {
            Logger.getLogger(MedlRecordUI.class.getName()).log(Level.SEVERE, null, dbe);
            return 0;
        } catch (Exception e) {
            Logger.getLogger(MedlRecordUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }

    public boolean updateMedicalRecord(MedRecordDTO medRecordDTO) {
        try {
            medRecordService.updateMedicalRecord(medRecordDTO);
            return true;
        } catch (DatabaseError dbe) {
            Logger.getLogger(MedlRecordUI.class.getName()).log(Level.SEVERE, null, dbe);
            return false;
        } catch (Exception e) {
            Logger.getLogger(MedlRecordUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }

    public void deleteMedicalRecord(int id) {
        try {
            medRecordService.deleteMedicalRecord(id);
        } catch (DatabaseError dbe) {
            Logger.getLogger(MedlRecordUI.class.getName()).log(Level.SEVERE, null, dbe);
        } catch (Exception e) {
            Logger.getLogger(MedlRecordUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }
}