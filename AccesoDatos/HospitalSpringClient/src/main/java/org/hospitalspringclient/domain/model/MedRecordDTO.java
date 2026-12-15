package org.hospitalspringclient.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MedRecordDTO {

        private int id;
        private String description;
        private String date;
        private int idPatient;
        private int idDoctor;
        private List<String> medications;

        public MedRecordDTO(int id, String description, String date, List<String> medications) {
                this.id = id;
                this.description = description;
                this.date = date;
                this.medications = medications;
        }
}

