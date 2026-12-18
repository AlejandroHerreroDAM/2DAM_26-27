package dao.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name = "patients", schema = "alejandroherrero_hospital", uniqueConstraints = {@UniqueConstraint(name = "unique_name_dob",
        columnNames = {"name", "date_of_birth"})})
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "patient_id", nullable = false)
    private int id;

    @Column(name="name", nullable = false, length = 50)
    private String name;

    @Column(name = "date_of_birth")
    private LocalDate birthDate;

    @Column(name = "phone", length = 20)
    private String phone;


    @OneToOne(mappedBy = "patient", cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Credential credential;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.REMOVE)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<MedicalRecord> medicalRecords;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.REMOVE)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Appointment> appointments;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.REMOVE)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<PatientPayment> payments;

    @Transient
    private BigDecimal totalPayments;

    public Patient(int id) {
        this.id = id;
    }

}
