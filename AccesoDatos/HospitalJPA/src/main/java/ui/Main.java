package ui;

import common.Constants;
import domain.exceptions.AppError;
import domain.model.CredentialDTO;
import domain.model.MedRecordDTO;
import domain.model.PatientDTO;
import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    static void main() {
        SeContainerInitializer initializer = SeContainerInitializer.newInstance();
        final SeContainer container = initializer.initialize();
        PatientUI patientui = container.select(PatientUI.class).get();
        DoctorUI doctorui = container.select(DoctorUI.class).get();
        CredentialUI credentialui = container.select(CredentialUI.class).get();
        MedlRecordUI medlRecordUI = container.select(MedlRecordUI.class).get();

        System.out.println("""
                            Hospital CRUD application
                            Please login to continue
                            Username: """);
        System.out.println("Password: ");

        Scanner sc = new Scanner(System.in);
        String username = sc.nextLine();
        String password = sc.nextLine();

        boolean loggedIn = false;
        try {
            CredentialDTO credential = credentialui.getByUsername(username);
            loggedIn = credential.getPassword().equals(password);
        } catch (AppError ae) {
            System.out.println(Constants.APP_ERROR);
        }

        if (loggedIn) {
            System.out.println("Login successful!");
            int option;

            do {
                System.out.println("""
             
                Hospital CRUD Application
                1. Get all Patients
                2. Add Patient
                3. Update Patient
                4. Delete Patient
                5. Get all Doctors
                6. Get all Medical Records by patient
                7. Add Medical Record
                8. Update Medical Record
                9. Delete Medical Record
                10. Restore deleted patient
                11. Exit
                """);

                System.out.print("Enter your choice: ");
                option = sc.nextInt();
                sc.nextLine();

                switch (option) {
                    case 1:
                        System.out.println("List of patients:");
                        patientui.getPatients().forEach(p -> System.out.println("  -> " + p));
                        break;

                    case 2:
                        System.out.println("--- Add Patient ---");
                        System.out.print("Name: ");
                        String pName = sc.nextLine();
                        System.out.print("Date of Birth (YYYY-MM-DD): ");
                        String pDob = sc.nextLine();
                        System.out.print("Phone: ");
                        String pPhone = sc.nextLine();
                        System.out.print("Username: ");
                        String pUser = sc.nextLine();
                        System.out.print("Password: ");
                        String pPass = sc.nextLine();
                        
                        PatientDTO patient = new PatientDTO(0, pName, LocalDate.parse(pDob), pPhone, 0, pUser, pPass);
                        patientui.addPatient(patient);
                        System.out.println("Patient added successfully.");
                        break;
                        
                    case 3:
                        System.out.println("--- Update Patient ---");
                        System.out.print("Patient ID to update: ");
                        int uId = sc.nextInt();
                        sc.nextLine();
                        System.out.print("New Name: ");
                        String uName = sc.nextLine();
                        System.out.print("New Date of Birth (YYYY-MM-DD): ");
                        String uDob = sc.nextLine();
                        System.out.print("New Phone: ");
                        String uPhone = sc.nextLine();
                        System.out.print("New Username: ");
                        String uUser = sc.nextLine();
                        System.out.print("New Password: ");
                        String uPass = sc.nextLine();
                        
                        PatientDTO patient2 = new PatientDTO(uId, uName, LocalDate.parse(uDob), uPhone, 0, uUser, uPass);
                        patientui.updatePatient(patient2);
                        System.out.println("Patient updated successfully.");
                        break;

                    case 4:
                        System.out.println("--- Delete Patient ---");
                        System.out.print("Enter Patient ID to delete: ");
                        int delId = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Are you sure you want to delete this patient? (yes/no): ");
                        String confirmationInput = sc.nextLine();
                        boolean confirmation = confirmationInput.equalsIgnoreCase("yes");
                        patientui.deletePatient(delId,confirmation);
                        System.out.println("Patient deleted successfully.");
                        break;

                    case 5:
                        System.out.println("List of doctors:");
                        doctorui.getDoctors().forEach(d -> System.out.println("  -> " + d));
                        break;

                    case 6:
                        System.out.print("Enter Patient ID to view medical records: ");
                        int vPatId = sc.nextInt();
                        sc.nextLine();
                        System.out.println("Medical records for patient ID " + vPatId + ":");
                        medlRecordUI.getAllRecordsByPatientID(vPatId).forEach(m -> System.out.println("  -> " + m));
                        break;

                    case 7:
                        System.out.println("--- Add Medical Record ---");
                        System.out.print("Diagnosis: ");
                        String mDiag = sc.nextLine();
                        System.out.print("Date (YYYY-MM-DD): ");
                        String mDate = sc.nextLine();
                        System.out.print("Patient ID: ");
                        int mPat = sc.nextInt();
                        System.out.print("Doctor ID: ");
                        int mDoc = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Medications (comma separated): ");
                        String meds = sc.nextLine();
                        
                        MedRecordDTO medRecordDTO = new MedRecordDTO(0, mDiag, mDate, mPat, mDoc, List.of(meds.split(",")));
                        medlRecordUI.addMedicalRecord(medRecordDTO);
                        System.out.println("Medical Record added successfully.");
                        break;

                    case 8:
                        System.out.println("--- Update Medical Record ---");
                        System.out.print("Record ID to update: ");
                        int umId = sc.nextInt();
                        sc.nextLine();
                        System.out.print("New Diagnosis: ");
                        String umDiag = sc.nextLine();
                        System.out.print("New Date (YYYY-MM-DD): ");
                        String umDate = sc.nextLine();
                        System.out.print("New Patient ID: ");
                        int umPat = sc.nextInt();
                        System.out.print("New Doctor ID: ");
                        int umDoc = sc.nextInt();
                        sc.nextLine();
                        
                        MedRecordDTO medRecordDTO2 = new MedRecordDTO(umId, umDiag, umDate, umPat, umDoc, null);
                        medlRecordUI.updateMedicalRecord(medRecordDTO2);
                        System.out.println("Medical Record updated successfully.");
                        break;

                    case 9:
                        System.out.println("--- Delete Medical Record ---");
                        System.out.print("Enter Record ID to delete: ");
                        int delMedId = sc.nextInt();
                        sc.nextLine();
                        medlRecordUI.deleteMedicalRecord(delMedId);
                        System.out.println("Medical Record deleted successfully.");
                        break;
                    case 10:
                        System.out.println("--- Restore Deleted Patient ---");
                        System.out.print("Enter Patient ID to restore: ");
                        int resId = sc.nextInt();
                        sc.nextLine();
                        patientui.restorePatient(resId);
                        System.out.println("Patient restored successfully.");
                        break;
                    case 11:
                        System.out.println("Exiting...");
                        break;

                    default:
                        System.out.println("Invalid option!");
                }

            } while (option != 11);

        } else {
            System.out.println("Login failed!");
    }
}
}
