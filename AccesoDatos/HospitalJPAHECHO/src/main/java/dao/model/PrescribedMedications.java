package dao.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlTransient;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Entity
@Table(name = "prescribed_medications")
public class PrescribedMedications {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prescription_id")
    @XmlTransient
    private int prescriptionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "record_id", nullable = false)
    @XmlTransient
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private MedicalRecord medicalRecord;

    @Column(name = "medication_name", length = 100)
    private String medicationName;

    @Column(name = "dosage", length = 50)
    private String dosage;

    public PrescribedMedications(int prescriptionId, int recordId, String medicationName, String dosage) {
        this.prescriptionId = prescriptionId;
        this.medicationName = medicationName;
        this.dosage = dosage;
        if (recordId != 0) {
            MedicalRecord record = new MedicalRecord();
            record.setMedicalRecordId(recordId);
            this.medicalRecord = record;
        }
    }

    @Transient
    public int getRecordId() {
        return medicalRecord == null ? 0 : medicalRecord.getMedicalRecordId();
    }

    @Transient
    public void setRecordId(int recordId) {
        if (recordId == 0) {
            medicalRecord = null;
        } else {
            MedicalRecord record = new MedicalRecord();
            record.setMedicalRecordId(recordId);
            medicalRecord = record;
        }
    }
}
