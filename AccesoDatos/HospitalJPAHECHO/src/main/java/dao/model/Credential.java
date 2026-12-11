package dao.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@Entity
@Table(name = "credentials")
public class Credential {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private int userId;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Patient patient;

    @Column(name = "doctor_id")
    private Integer doctorId;

    public Credential(int userId, String username, String password, int patientId, int doctorId) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.doctorId = doctorId == 0 ? null : doctorId;
        if (patientId != 0) {
            Patient patient = new Patient();
            patient.setId(patientId);
            this.patient = patient;
        }
    }

    @Transient
    public int getPatientId() {
        return patient == null ? 0 : patient.getId();
    }

    @Transient
    public void setPatientId(int patientId) {
        if (patientId == 0) {
            patient = null;
        } else {
            Patient reference = new Patient();
            reference.setId(patientId);
            patient = reference;
        }
    }
}
