package dao.model;

import jakarta.persistence.*;

import lombok.*;

@Data
@NoArgsConstructor

@Entity
@Table(name = "prescribed_medications", schema = "alejandroherrero_hospital")
public class PrescribedMedications {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prescription_id")
    private int prescriptionId;


    @Column(name = "record_id", nullable = false, insertable = false, updatable = false)
    private int recordId;

    @Column(name = "medication_name", length = 100)
    private String medicationName;

    @Column(name = "dosage", length = 50)
    private String dosage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false)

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
