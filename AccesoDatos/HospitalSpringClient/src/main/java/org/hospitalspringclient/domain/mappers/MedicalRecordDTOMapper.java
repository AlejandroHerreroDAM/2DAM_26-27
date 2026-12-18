package org.hospitalspringclient.domain.mappers;


import org.hospitalspringclient.dao.model.MedicalRecord;
import org.hospitalspringclient.dao.model.Patient;
import org.hospitalspringclient.dao.model.PrescribedMedications;
import org.hospitalspringclient.domain.model.MedicalRecordDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class MedicalRecordDTOMapper {

    public MedicalRecord dtoToEntity(MedicalRecordDTO medicalRecordDTO) {
        List<PrescribedMedications> medications = new ArrayList<>();
        if (medicalRecordDTO.getMedications() != null) {
            for (String name : medicalRecordDTO.getMedications()) {
                if (name != null && !name.isBlank()) {
                    medications.add(new PrescribedMedications(0, 0, name.trim(), ""));
                }
            }
        }

        MedicalRecord medicalRecord = new MedicalRecord(
                medicalRecordDTO.getId(),
                new Patient(medicalRecordDTO.getIdPatient()),
                medicalRecordDTO.getIdDoctor(),
                medicalRecordDTO.getDescription(),
                LocalDate.parse(medicalRecordDTO.getDate()),
                medications
        );
        for (PrescribedMedications medication : medications) {
            medication.setRecord(medicalRecord);
        }
        return medicalRecord;
    }

    public MedicalRecordDTO entityToDto(MedicalRecord medicalRecord) {
        List<String> medications = new ArrayList<>();
        if (medicalRecord.getPrescribedMedications() != null) {
            for (PrescribedMedications medication : medicalRecord.getPrescribedMedications()) {
                medications.add(medication.getMedicationName());
            }
        }
        return new MedicalRecordDTO(
                medicalRecord.getMedicalRecordId(),
                medicalRecord.getDiagnosis(),
                medicalRecord.getAdmission_Date().toString(),
                medicalRecord.getPatient().getId(),
                medicalRecord.getDoctorId(),
                medications
        );
    }
}
