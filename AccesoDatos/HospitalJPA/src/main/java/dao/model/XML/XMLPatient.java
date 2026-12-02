package dao.model.XML;

import dao.model.Appointment;
import dao.model.MedicalRecord;
import dao.model.PatientPayment;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"id", "name", "birthDate", "phone", "medicalRecords", "appointments", "payments"})
public class XMLPatient {
    // Se guarda para poder buscar y restaurar al paciente con su id original
    private int id;
    private String name;
    @XmlJavaTypeAdapter(value = LocalDateAdapter.class)
    private LocalDate birthDate;
    private String phone;

    @XmlElementWrapper(name = "medicalRecords")
    @XmlElement(name = "medicalRecord")
    private List<MedicalRecord> medicalRecords = new ArrayList<>();

    @XmlElementWrapper(name = "appointments")
    @XmlElement(name = "appointment")
    private List<Appointment> appointments = new ArrayList<>();

    @XmlElementWrapper(name = "payments")
    @XmlElement(name = "payment")
    private List<PatientPayment> payments = new ArrayList<>();
}
