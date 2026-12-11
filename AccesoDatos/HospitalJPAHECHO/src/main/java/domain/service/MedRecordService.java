package domain.service;

import dao.interfaces.MedRecordRepository;
import dao.model.MedicalRecord;
import domain.mappers.MedRecordDTOMapper;
import domain.model.MedRecordDTO;
import jakarta.inject.Inject;

import java.util.List;

public class MedRecordService {
    private final MedRecordRepository medicalRecordRepository;
    private final MedRecordDTOMapper medicalRecordMapper;

    @Inject
    public MedRecordService(MedRecordRepository medicalRecordRepository, MedRecordDTOMapper medicalRecordMapper) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.medicalRecordMapper = medicalRecordMapper;
    }

    //Forma de ethan
    public List<MedRecordDTO> getAllRecordsByPatientID(int patientId) {
        return medicalRecordRepository.getAllByPatientId(patientId).stream().map(medicalRecordMapper::entityToDto).toList();
    }

    public int addMedicalRecord(MedRecordDTO medRecordDTO) {
        MedicalRecord medicalRecord = medicalRecordMapper.dtoToEntity(medRecordDTO);
        return medicalRecordRepository.save(medicalRecord);
    }

    public void updateMedicalRecord(MedRecordDTO medRecordDTO) {
        medicalRecordRepository.update(medicalRecordMapper.dtoToEntity(medRecordDTO));
    }

    public void deleteMedicalRecord(int id) {
        medicalRecordRepository.delete(id);
    }
}
