package org.hospitalspringclient.domain.service;

import org.hospitalspringclient.common.Constants;
import org.hospitalspringclient.dao.interfaces.PatientRepository;
import org.hospitalspringclient.dao.model.Patient;
import org.hospitalspringclient.dao.model.Credential;
import org.hospitalspringclient.domain.mappers.PatientDTOMapper;
import org.hospitalspringclient.domain.model.CredentialDTO;
import org.hospitalspringclient.domain.model.PatientDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final PatientDTOMapper patientMapper;


    public PatientService(PatientRepository patientRepository, PatientDTOMapper patientMapper) {
        this.patientRepository = patientRepository;
        this.patientMapper = patientMapper;
    }

    public List<PatientDTO> getAllPatients(){
        List<Patient> patients = patientRepository.findAll();
        List<PatientDTO> patientsDTO = new ArrayList<>();
        for (Patient patient : patients) {
            patientsDTO.add(patientMapper.entityToDto(patient));
        }
        return patientsDTO;
    }

    public int addPatient(PatientDTO patient, CredentialDTO credential) {
        validatePatient(patient);
        validateCredential(credential);

        Credential credentialEntity = new Credential();
        credentialEntity.setUsername(credential.getUsername().trim());
        credentialEntity.setPassword(credential.getPassword());
        Patient patientEntity = patientMapper.dtoToEntity(patient);
        credentialEntity.setPatient(patientEntity);
        patientEntity.setCredential(credentialEntity);
        return patientRepository.save(patientEntity).getId();
    }

    public void updatePatient(PatientDTO patient){
        validatePatient(patient);
        patientRepository.save(patientMapper.dtoToEntity(patient));
    }

    public void deletePatient(int id, boolean b){
            patientRepository.deleteById(id);
    }

    private void validatePatient(PatientDTO patient) {
        if (patient == null) {
            throw new IllegalArgumentException(Constants.NULL_PATIENT);
        }
        if (patient.getName() == null || patient.getName().isBlank()) {
            throw new IllegalArgumentException(Constants.REQUIRED_PATIENT_NAME);
        }
        if (patient.getBirthDate() == null) {
            throw new IllegalArgumentException(Constants.REQUIRED_BIRTH_DATE);
        }
    }

    private void validateCredential(CredentialDTO credential) {
        if (credential == null
                || credential.getUsername() == null
                || credential.getUsername().isBlank()
                || credential.getPassword() == null
                || credential.getPassword().isBlank()) {
            throw new IllegalArgumentException(Constants.REQUIRED_CREDENTIALS);
        }
    }
}
