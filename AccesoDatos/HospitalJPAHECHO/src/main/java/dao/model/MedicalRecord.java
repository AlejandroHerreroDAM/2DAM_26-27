package dao.model;

import dao.model.XML.LocalDateAdapter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Entity
@Table(name = "medical_records")
public class MedicalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    @XmlTransient
    private int medicalRecordId;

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

    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "admission_date")
    @XmlJavaTypeAdapter(value = LocalDateAdapter.class)
    private LocalDate admission_Date;

    @OneToMany(mappedBy = "medicalRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    @XmlElementWrapper(name = "prescribedMedications")
    @XmlElement(name = "medication")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<PrescribedMedications> prescribedMedications;

    public MedicalRecord(int medicalRecordId, int patientId, int doctorId, String diagnosis,
                         LocalDate admissionDate, List<PrescribedMedications> prescribedMedications) {
        this.medicalRecordId = medicalRecordId;
        setPatientId(patientId);
        setDoctorId(doctorId);
        this.diagnosis = diagnosis;
        this.admission_Date = admissionDate;
        setPrescribedMedications(prescribedMedications);
    }

    public void setPrescribedMedications(List<PrescribedMedications> medications) {
        this.prescribedMedications = medications;
        if (medications != null) {
            medications.forEach(medication -> medication.setMedicalRecord(this));
        }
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
