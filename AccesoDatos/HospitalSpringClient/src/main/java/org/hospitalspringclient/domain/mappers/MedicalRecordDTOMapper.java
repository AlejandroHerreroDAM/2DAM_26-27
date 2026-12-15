package org.hospitalspringclient.domain.mappers;


import org.hospitalspringclient.dao.model.MedicalRecord;
import org.hospitalspringclient.dao.model.Patient;
import org.hospitalspringclient.domain.model.MedicalRecordDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class MedicalRecordDTOMapper {

    public MedicalRecord dtoToEntity(MedicalRecordDTO medicalRecordDTO) {
        return new MedicalRecord(
                medicalRecordDTO.getId(),
                new Patient(medicalRecordDTO.getIdPatient()),
                medicalRecordDTO.getIdDoctor(),
                medicalRecordDTO.getDescription(),
                LocalDate.parse(medicalRecordDTO.getDate()),
                null
        );
    }

    public MedicalRecordDTO entityToDto(MedicalRecord medicalRecord) {
        return new MedicalRecordDTO(
                medicalRecord.getMedicalRecordId(),
                medicalRecord.getDiagnosis(),
                medicalRecord.getAdmission_Date().toString(),
                medicalRecord.getPatient().getId(),
                medicalRecord.getDoctorId()
        );
    }
}
