package dao.model;

import dao.model.XML.LocalDateAdapter;
import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.*;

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

    @XmlJavaTypeAdapter(value = LocalDateAdapter.class)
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
