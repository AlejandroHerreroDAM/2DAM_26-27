package domain.mappers;

import dao.model.Credential;
import dao.model.Patient;
import domain.model.PatientDTO;

public class PatientDTOMapper {

    public Patient dtoToEntity(PatientDTO patientDTO) {
        Credential credential = null;
        if (patientDTO.getUserName() != null || patientDTO.getPassword() != null) {
            credential = new Credential(0, patientDTO.getUserName(), patientDTO.getPassword(), patientDTO.getId(), 0);
        }
        return new Patient(
                patientDTO.getId(),
                patientDTO.getName(),
                patientDTO.getBirthDate(),
                patientDTO.getPhone(),
                credential = new Credential(0, patientDTO.getUserName(), patientDTO.getPassword(), patientDTO.getId(), null)
                );
    }

    public PatientDTO entityToDto(Patient patient) {
        String username = null;
        String password = null;
        if (patient.getCredential() != null) {
            username = patient.getCredential().getUsername();
            password = patient.getCredential().getPassword();
        }
        return new PatientDTO(
                patient.getId(),
                patient.getName(),
                patient.getBirthDate(),
                patient.getPhone(),
                0,
                username,
                password
        );
    }

    public PatientDTO entityToDto(Patient patient, Credential credential) {
        if (credential != null) {
            patient.setCredential(credential);
        }
        return entityToDto(patient);
    }
}
