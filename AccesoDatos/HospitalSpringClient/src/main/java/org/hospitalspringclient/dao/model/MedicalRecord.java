package org.hospitalspringclient.dao.model;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Entity
@Table(name = "medical_records", schema = "alejandroherrero_hospital")
public class MedicalRecord {
    @XmlTransient
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private int medicalRecordId;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "doctor_id", nullable = false)
    private int doctorId;

    @Column(name = "diagnosis")
    private String diagnosis;

    @Column(name = "admission_date")
    private LocalDate admission_Date;

    @OneToMany(mappedBy = "record", cascade = CascadeType.ALL, orphanRemoval = true)
    @XmlElementWrapper(name = "prescribedMedications")
    @XmlElement(name = "medication")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<PrescribedMedications> prescribedMedications;

    public MedicalRecord(
            int medicalRecordId,
            Patient patient,
            int doctorId,
            String diagnosis,
            LocalDate admission_Date,
            List<PrescribedMedications> prescribedMedications
    ) {
        this.medicalRecordId = medicalRecordId;
        this.patient = patient;
        this.doctorId = doctorId;
        this.diagnosis = diagnosis;
        this.admission_Date = admission_Date;
        this.prescribedMedications = prescribedMedications;
    }
}
