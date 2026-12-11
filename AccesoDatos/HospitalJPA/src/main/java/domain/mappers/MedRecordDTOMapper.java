package domain.mappers;

import dao.model.MedicalRecord;
import dao.model.Patient;
import dao.model.PrescribedMedications;
import domain.model.MedRecordDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MedRecordDTOMapper {

    public MedicalRecord dtoToEntity(MedRecordDTO dto) {
        List<PrescribedMedications> meds = new ArrayList<>();
        if (dto.getMedications() != null) {
            for (String name : dto.getMedications()) {
                meds.add(new PrescribedMedications(0, 0, name.trim(), ""));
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
