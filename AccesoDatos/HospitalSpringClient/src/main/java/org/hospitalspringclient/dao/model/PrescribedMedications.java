package org.hospitalspringclient.dao.model;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlTransient;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Entity
@Table(name = "prescribed_medications", schema = "alejandroherrero_hospital")
public class PrescribedMedications {
    @XmlTransient
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prescription_id")
    private int prescriptionId;

    @XmlTransient
    @Column(name = "record_id", nullable = false, insertable = false, updatable = false)
    private int recordId;

    @Column(name = "medication_name", length = 100)
    private String medicationName;

    @Column(name = "dosage", length = 50)
    private String dosage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false)
    @XmlTransient
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private MedicalRecord record;

    public PrescribedMedications(
            int prescriptionId,
            int recordId,
            String medicationName,
            String dosage
    ) {
        this.prescriptionId = prescriptionId;
        this.recordId = recordId;
        this.medicationName = medicationName;
        this.dosage = dosage;
    }
}
