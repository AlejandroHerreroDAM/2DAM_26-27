package domain.service;

import dao.interfaces.MedRecordRepository;
import dao.interfaces.PatientRepository;
import dao.model.Patient;
import domain.mappers.PatientDTOMapper;
import domain.model.PatientDTO;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class PatientService {
    private final PatientRepository patientRepository;
    private final PatientDTOMapper patientMapper;
    private final MedRecordRepository medRecordRepository;

    @Inject
    public PatientService(PatientRepository patientRepository, PatientDTOMapper patientMapper, MedRecordRepository medRecordRepository){
        this.patientRepository = patientRepository;
        this.patientMapper = patientMapper;
        this.medRecordRepository = medRecordRepository;
    }

    public List<PatientDTO> getPatients(){
        List<Patient> patients = patientRepository.getAll();
        List<PatientDTO> patientsDTO = new ArrayList<>();
        for (Patient patient : patients) {
            PatientDTO patientDTO = patientMapper.entityToDto(patient);
            patientsDTO.add(patientDTO);
        }
        return patientsDTO;
    }

    public int addPatient(PatientDTO patientDto){
       Patient patient = patientMapper.dtoToEntity(patientDto);
       int result = patientRepository.save(patient);
       return result;
    }

    public void updatePatient(PatientDTO patientDto){
        patientRepository.update(patientMapper.dtoToEntity(patientDto));
    }

    public void deletePatient(int id, boolean confirmation){
        patientRepository.delete(id, confirmation);
    }

    public boolean hasMedicalRecords(int patientId) {
        return !medRecordRepository.getAllByPatientId(patientId).isEmpty();
    }

}
