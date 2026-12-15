package org.hospitalspringclient.domain.service;

import org.hospitalspringclient.dao.model.MedicalRecord;
import org.hospitalspringclient.dao.interfaces.MedicalRecordRepository;
import org.hospitalspringclient.domain.mappers.MedicalRecordDTOMapper;
import org.hospitalspringclient.domain.model.MedicalRecordDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordsRepository;
    private final MedicalRecordDTOMapper medicalRecordDTOMapper;

    public MedicalRecordService(MedicalRecordRepository medicalRecordsRepository, MedicalRecordDTOMapper medicalRecordDTOMapper) {
        this.medicalRecordsRepository = medicalRecordsRepository;
        this.medicalRecordDTOMapper = medicalRecordDTOMapper;
    }

    public List<MedicalRecordDTO> getAllByIdMedicalRecords(int patientId){
        List<MedicalRecord> medicalRecords = medicalRecordsRepository.getAllById(patientId);
        List<MedicalRecordDTO> medicalRecordDTO = new ArrayList<>();
        for (MedicalRecord medicalRecord : medicalRecords) {
            medicalRecordDTO.add(medicalRecordDTOMapper.entityToDto(medicalRecord));
        }
        return medicalRecordDTO;
    }

    public int addMedicalRecord(MedicalRecordDTO medicalRecord){
        return medicalRecordsRepository.add(medicalRecordDTOMapper.dtoToEntity(medicalRecord));
    }

    public void updateMedicalRecord(MedicalRecordDTO medicalRecord){
        medicalRecordsRepository.update(medicalRecordDTOMapper.dtoToEntity(medicalRecord));
    }

    public void deleteMedicalRecord(int medicalRecordId){
        medicalRecordsRepository.delete(medicalRecordId);
    }

}
