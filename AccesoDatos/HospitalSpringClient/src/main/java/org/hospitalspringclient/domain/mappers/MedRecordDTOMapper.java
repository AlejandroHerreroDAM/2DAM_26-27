package org.hospitalspringclient.domain.mappers;



import org.hospitalspringclient.dao.model.MedicalRecord;
import org.hospitalspringclient.dao.model.Patient;
import org.hospitalspringclient.dao.model.PrescribedMedications;
import org.hospitalspringclient.domain.model.MedRecordDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class MedRecordDTOMapper {

    public MedicalRecord dtoToEntity(MedRecordDTO dto) {
        List<PrescribedMedications> meds = new ArrayList<>();
        if (dto.getMedications() != null) {
            for (String name : dto.getMedications()) {
                if (name == null) {
                    continue;
                }
                String medicationName = name.trim();
                if (!medicationName.isEmpty()) {
                    meds.add(new PrescribedMedications(0, 0, medicationName, ""));
                }
            }
        }
        MedicalRecord medicalRecord = new MedicalRecord(
                dto.getId(),
                new Patient(dto.getIdPatient()),
                dto.getIdDoctor(),
                dto.getDescription(),
                LocalDate.parse(dto.getDate()),
                meds);
        for (PrescribedMedications medication : meds) {
            medication.setRecord(medicalRecord);
        }
        return medicalRecord;
    }

    public MedRecordDTO entityToDto(MedicalRecord mr) {
        List<String> medications = new ArrayList<>();
        if (mr.getPrescribedMedications() != null) {
            for (PrescribedMedications med : mr.getPrescribedMedications()) {
                medications.add(med.getMedicationName());
            }
        }
        return new MedRecordDTO(
                mr.getMedicalRecordId(),
                mr.getDiagnosis(),
                mr.getAdmission_Date().toString(),
                mr.getPatient().getId(),
                mr.getDoctorId(),
                medications);
    }
}
