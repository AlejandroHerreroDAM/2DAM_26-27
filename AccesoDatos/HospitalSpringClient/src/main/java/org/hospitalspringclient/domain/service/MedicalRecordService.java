package org.hospitalspringclient.domain.service;

import org.hospitalspringclient.dao.model.MedicalRecord;
import org.hospitalspringclient.dao.interfaces.MedicalRecordRepository;
import org.hospitalspringclient.domain.mappers.MedRecordDTOMapper;
import org.hospitalspringclient.domain.model.MedRecordDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordsRepository;
    private final MedRecordDTOMapper medicalRecordDTOMapper;

    public MedicalRecordService(MedicalRecordRepository medicalRecordsRepository, MedRecordDTOMapper medicalRecordDTOMapper) {
        this.medicalRecordsRepository = medicalRecordsRepository;
        this.medicalRecordDTOMapper = medicalRecordDTOMapper;
    }

    public List<MedRecordDTO> getAllByIdMedicalRecords(int patientId){
        List<MedicalRecord> medicalRecords = medicalRecordsRepository.findAllByPatient_Id(patientId);
        List<MedRecordDTO> medicalRecordDTO = new ArrayList<>();
        for (MedicalRecord medicalRecord : medicalRecords) {
            medicalRecordDTO.add(medicalRecordDTOMapper.entityToDto(medicalRecord));
        }
        return medicalRecordDTO;
    }

    public int addMedicalRecord(MedRecordDTO medicalRecord){
        return medicalRecordsRepository.save(medicalRecordDTOMapper.dtoToEntity(medicalRecord))
                .getMedicalRecordId();
    }

    public void updateMedicalRecord(MedRecordDTO medicalRecord){
        medicalRecordsRepository.save(medicalRecordDTOMapper.dtoToEntity(medicalRecord));
    }

    public void deleteMedicalRecord(int medicalRecordId){
        medicalRecordsRepository.deleteById(medicalRecordId);
    }

}
