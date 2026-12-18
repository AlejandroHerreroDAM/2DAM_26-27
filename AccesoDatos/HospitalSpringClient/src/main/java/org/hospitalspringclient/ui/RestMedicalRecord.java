package org.hospitalspringclient.ui;

import org.hospitalspringclient.domain.model.MedRecordDTO;
import org.hospitalspringclient.domain.service.MedicalRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://127.0.0.1:5500")
public class RestMedicalRecord {
    private final MedicalRecordService medicalRecordService;

    public RestMedicalRecord(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }


    @GetMapping("/patients/{patientId}/medRecords")
    public List<MedRecordDTO> getMedicalRecords(@PathVariable int patientId) {
        return medicalRecordService.getAllByIdMedicalRecords(patientId);
    }

    @PostMapping("/patients/medRecords")
    public int addMedRecord(@RequestBody MedRecordDTO medicalRecordUI) {
        return medicalRecordService.addMedicalRecord(medicalRecordUI);

    }

    @DeleteMapping("/patients/medRecords/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMedRecord(@PathVariable int id) {
        medicalRecordService.deleteMedicalRecord(id);
    }

    @PutMapping("/patients/medRecords")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMedRecord(@RequestBody MedRecordDTO medicalRecordUI) {
        medicalRecordService.updateMedicalRecord(medicalRecordUI);
    }

}
