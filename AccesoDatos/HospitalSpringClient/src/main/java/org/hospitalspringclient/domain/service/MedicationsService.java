package org.hospitalspringclient.domain.service;

import org.hospitalspringclient.dao.repositories.SpringMedicationsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicationsService {

    private final SpringMedicationsRepository medicationsRepository;

    public MedicationsService(SpringMedicationsRepository medicationsRepository) {
        this.medicationsRepository = medicationsRepository;
    }

    public List<String> getAllMedications(){
        return medicationsRepository.getAll();
    }
}
