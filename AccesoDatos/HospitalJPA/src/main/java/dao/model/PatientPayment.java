package dao.model;

import dao.model.XML.LocalDateAdapter;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class PatientPayment {
    @XmlTransient
    private int paymentId;
    @XmlTransient
    private int patientId;
    private double amount;
    @XmlJavaTypeAdapter(value = LocalDateAdapter.class)
    private LocalDate paymentDate;
}
