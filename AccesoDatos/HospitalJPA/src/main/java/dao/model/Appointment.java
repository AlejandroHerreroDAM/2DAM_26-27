package dao.model;

import dao.model.XML.LocalDateAdapter;
import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Entity
@Table(name = "appointments", schema = "alejandroherrero_hospital")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appointment_id")
    @XmlTransient
    private int appointment_id;

    @Column(name = "patient_id", nullable = false)
    @XmlTransient
    private int patientId;

    @Column(name = "doctor_id", nullable = false)
    private int doctorId;

    @XmlJavaTypeAdapter(value = LocalDateAdapter.class)
    @Column(name = "appointment_date")
    private LocalDateTime appointmentDate;
}
