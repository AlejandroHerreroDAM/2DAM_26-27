package dao.model;

import dao.model.XML.LocalDateAdapter;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class MedicalRecord {
    @XmlTransient
    private int medicalRecordId;
    @XmlTransient
    private int patientId;
    private int doctorId;
    private String diagnosis;
    @XmlJavaTypeAdapter(value = LocalDateAdapter.class)
    private LocalDate admission_Date;
    @XmlElementWrapper(name = "prescribedMedications")
    @XmlElement(name = "medication")
    private List<PrescribedMedications> prescribedMedications;
}
