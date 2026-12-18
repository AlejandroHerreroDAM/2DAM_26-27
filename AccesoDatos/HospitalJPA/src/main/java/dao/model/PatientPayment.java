package dao.model;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
@Data
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name = "patient_payments", schema = "alejandroherrero_hospital")
public class PatientPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private int paymentId;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;


    @Column(name = "payment_date")
    private LocalDate paymentDate;
}
