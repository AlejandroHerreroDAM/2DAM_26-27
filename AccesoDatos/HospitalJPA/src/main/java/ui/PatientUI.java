package ui;


import common.Constants;
import domain.exceptions.AppError;
import domain.exceptions.DatabaseError;
import domain.exceptions.DuplicatedUsernameError;
import domain.model.PatientDTO;
import domain.service.PatientService;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PatientUI {
    private final PatientService patientService;

    @Inject
    public PatientUI(PatientService patientService){
        this.patientService = patientService;
    }

    public List<PatientDTO> getPatients() {
        List<PatientDTO> patientsDTO= new ArrayList<>();
        try {patientsDTO = patientService.getPatients();}
        catch (DatabaseError dbe){
            Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, dbe);
        }catch (Exception e){
            Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }return  patientsDTO;
    }

    public int addPatient(PatientDTO patient){
        Scanner sc = new Scanner(System.in);
        int id = 0;
        while (true) {
            try {
                id = patientService.addPatient(patient);
                break;
            } catch (DuplicatedUsernameError e){
                System.out.println(Constants.DUPLICATED_USERNAME_ERROR);
                System.out.print("Enter new username: ");
                String answer = sc.nextLine().trim();
                patient.setUserName(answer);
            } catch (DatabaseError dbe){
                Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, dbe);
                break;
            } catch (Exception e){
                Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, e);
                throw new AppError(Constants.APP_ERROR);
            }
        }
        return id;
    }

    public boolean updatePatient(PatientDTO patient){
        try {
            patientService.updatePatient(patient);
            return true;
        } catch (DatabaseError dbe) {
            Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, dbe);
            return false;
        } catch (Exception e) {
            Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }

    public boolean deletePatient(int id, boolean confirmation){
        try {
            patientService.deletePatient(id, confirmation);
            return true;
        } catch (DatabaseError dbe) {
            Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, dbe);
            return false;
        } catch (Exception e) {
            Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }

    public boolean hasMedicalRecords(int patientId) {
        try {
            return patientService.hasMedicalRecords(patientId);
        } catch (Exception e) {
            Logger.getLogger(PatientUI.class.getName()).log(Level.SEVERE, null, e);
            throw new AppError(Constants.APP_ERROR);
        }
    }

}
