package org.hospitalspringclient.dao.interfaces;

import org.hospitalspringclient.dao.model.PrescribedMedications;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MedicationsRepository extends JpaRepository<PrescribedMedications, Integer> {

    @Query("select distinct medication.medicationName from PrescribedMedications medication "
            + "where medication.medicationName is not null order by medication.medicationName")
    List<String> findAllMedicationNames();

}
