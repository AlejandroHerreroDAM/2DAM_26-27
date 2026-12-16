package org.hospitalspringclient.domain.mappers;



import org.hospitalspringclient.dao.model.MedicalRecord;
import org.hospitalspringclient.dao.model.Patient;
import org.hospitalspringclient.dao.model.PrescribedMedications;
import org.hospitalspringclient.domain.model.MedRecordDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MedRecordDTOMapper {

    public MedicalRecord dtoToEntity(MedRecordDTO dto) {
        List<PrescribedMedications> meds = null;
        if (dto.getMedications() != null) {
            meds = new ArrayList<>();
            for (String name : dto.getMedications()) {
                String medicationName = name.trim();
                if (!medicationName.isEmpty()) {
                    meds.add(new PrescribedMedications(0, 0, medicationName, ""));
                }
            }
        }
        return new MedicalRecord(
                dto.getId(),
                new Patient(dto.getIdPatient()),
                dto.getIdDoctor(),
                dto.getDescription(),
                LocalDate.parse(dto.getDate()),
                meds);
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
