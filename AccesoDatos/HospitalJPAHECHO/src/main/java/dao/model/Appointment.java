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
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import dao.model.XML.LocalDateTimeAdapter;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appointment_id")
    @XmlTransient
    private int appointment_id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    @XmlTransient
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    @XmlTransient
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Doctor doctor;

    @Column(name = "appointment_date")
    @XmlJavaTypeAdapter(value = LocalDateTimeAdapter.class)
    private LocalDateTime appointmentDate;

    public Appointment(int appointmentId, int patientId, int doctorId, LocalDate appointmentDate) {
        this(appointmentId, patientId, doctorId,
                appointmentDate == null ? null : appointmentDate.atStartOfDay());
    }

    public Appointment(int appointmentId, int patientId, int doctorId, LocalDateTime appointmentDate) {
        this.appointment_id = appointmentId;
        setPatientId(patientId);
        setDoctorId(doctorId);
        this.appointmentDate = appointmentDate;
    }

    @Transient
    public int getPatientId() {
        return patient == null ? 0 : patient.getId();
    }

    @Transient
    public void setPatientId(int patientId) {
        Patient reference = new Patient();
        reference.setId(patientId);
        patient = patientId == 0 ? null : reference;
    }

    @Transient
    public int getDoctorId() {
        return doctor == null ? 0 : doctor.getDoctorId();
    }

    @Transient
    public void setDoctorId(int doctorId) {
        Doctor reference = new Doctor();
        reference.setDoctorId(doctorId);
        doctor = doctorId == 0 ? null : reference;
    }
}
