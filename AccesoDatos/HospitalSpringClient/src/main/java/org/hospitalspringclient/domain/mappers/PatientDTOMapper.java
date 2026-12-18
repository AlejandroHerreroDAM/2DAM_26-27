package org.hospitalspringclient.domain.mappers;


import org.hospitalspringclient.dao.model.Credential;
import org.hospitalspringclient.dao.model.Patient;
import org.hospitalspringclient.domain.model.PatientDTO;
import org.springframework.stereotype.Component;

@Component
public class PatientDTOMapper {

    public Patient dtoToEntity(PatientDTO patientDTO) {
        Patient patient = new Patient(patientDTO.getId());
        patient.setName(patientDTO.getName());
        patient.setBirthDate(patientDTO.getBirthDate());
        patient.setPhone(patientDTO.getPhone());

        if (patientDTO.getUserName() != null && !patientDTO.getUserName().isBlank()
                && patientDTO.getPassword() != null && !patientDTO.getPassword().isBlank()) {
            Credential credential = new Credential(
                    0,
                    patientDTO.getUserName(),
                    patientDTO.getPassword(),
                    null,
                    null
            );
            credential.setPatient(patient);
            patient.setCredential(credential);
        }
        return patient;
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
