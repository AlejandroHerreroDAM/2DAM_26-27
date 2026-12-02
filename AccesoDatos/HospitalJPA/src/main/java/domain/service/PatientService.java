package domain.service;

import common.Constants;
import dao.interfaces.MedRecordRepository;
import dao.interfaces.PatientRepository;
import dao.model.Credential;
import dao.model.MedicalRecord;
import dao.model.Patient;
import dao.model.XML.XMLPatient;
import dao.repositories.XML.XMLPatientsRepository;
import domain.exceptions.DatabaseError;
import domain.mappers.PatientDTOMapper;
import domain.model.PatientDTO;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class PatientService {
    private final PatientRepository patientRepository;
    private final PatientDTOMapper patientMapper;
    private final MedRecordRepository medRecordRepository;
    private final XMLPatientsRepository xmlPatientsRepository;

    @Inject
    public PatientService(PatientRepository patientRepository, PatientDTOMapper patientMapper, MedRecordRepository medRecordRepository, XMLPatientsRepository xmlPatientsRepository){
        this.patientRepository = patientRepository;
        this.patientMapper = patientMapper;
        this.medRecordRepository = medRecordRepository;
        this.xmlPatientsRepository = xmlPatientsRepository;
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

    /* Otra forma de hacer el getall que me explicó  ethan
    public List<PatientDTO> getAll(){
        return patientRepository.getAll().stream().map(patientMapper::entityToDto).toList();
    }

    // Otra forma de hacer el get by lo q sea que me explicó ethan
    public List<PatientDTO> getByX(String x){
        return patientRepository.getAll().stream().filter(p->p.getX()==x).map(patientMapper::entityToDto).toList();
    }
    */

    public int addPatient(PatientDTO patientDto){
       Patient patient = patientMapper.dtoToEntity(patientDto);
       int result = patientRepository.save(patient);
       return result;
    }

    public void updatePatient(PatientDTO patientDto){
        patientRepository.update(patientMapper.dtoToEntity(patientDto));
    }

    public void deletePatient(int id, boolean confirmation){
        List<MedicalRecord> records = medRecordRepository.getAllByPatientId(id);
        if (confirmation && !records.isEmpty()) {
            Patient patient = patientRepository.getAll().stream().filter(p -> p.getId() == id).findFirst()
                    .orElseThrow(() -> new DatabaseError(Constants.NO_PATIENT_ERROR));
            //TODO Use xmlPatientsRepository.save(XMLPatient with all data included)
            xmlPatientsRepository.save(patient, records, patientRepository.getAppointmentsByPatient(id), patientRepository.getPaymentsByPatient(id));
        }
        patientRepository.delete(id, confirmation);
    }

    public void restorePatient(int id){
        XMLPatient backup = xmlPatientsRepository.get(id);
        Patient patient = new Patient(backup.getId(), backup.getName(), backup.getBirthDate(), backup.getPhone(), null);
        //TODO method should be patientRepository.save (patient) with all the information included in patient model
        patientRepository.restore(patient, backup.getMedicalRecords(), backup.getAppointments(), backup.getPayments());
        xmlPatientsRepository.delete(id);
    }
}
