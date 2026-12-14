package org.hospitalspringclient.dao.repositories;

import org.hospitalspringclient.dao.interfaces.MedicationsRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SpringMedicationsRepository implements MedicationsRepository {
    public List<String> getAll() {
        return List.of("Jarabe de palo","Fentanilo","Paracetamol");
    }
}
