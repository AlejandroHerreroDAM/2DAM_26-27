package dao.model;

import dao.model.XML.LocalDateAdapter;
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
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Entity
@Table(name = "patient_payments")
public class PatientPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    @XmlTransient
    private int paymentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    @XmlTransient
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Patient patient;

    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_date")
    @XmlJavaTypeAdapter(value = LocalDateAdapter.class)
    private LocalDate paymentDate;

    public PatientPayment(int paymentId, int patientId, double amount, LocalDate paymentDate) {
        this(paymentId, patientId, BigDecimal.valueOf(amount), paymentDate);
    }

    public PatientPayment(int paymentId, int patientId, BigDecimal amount, LocalDate paymentDate) {
        this.paymentId = paymentId;
        setPatientId(patientId);
        this.amount = amount;
        this.paymentDate = paymentDate;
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
}
