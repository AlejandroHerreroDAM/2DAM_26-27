package dao.model;

import dao.model.XML.LocalDateAdapter;
import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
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

    @XmlJavaTypeAdapter(value = LocalDateAdapter.class)
    @Column(name = "date_of_birth")
    private LocalDate birthDate;

    @Column(name = "phone", length = 20)
    private String phone;


    @OneToOne(mappedBy = "patient", cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private Credential credential;

    @Transient
    private BigDecimal totalPayments;

    public Patient(int id) {
        this.id = id;
    }

}
