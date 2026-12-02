package dao.repositories.XML;

import common.Configuration;
import common.Constants;
import dao.model.Appointment;
import dao.model.MedicalRecord;
import dao.model.Patient;
import dao.model.PatientPayment;
import dao.model.XML.XMLPatient;
import dao.model.XML.XMLPatientsModel;
import domain.exceptions.DatabaseError;
import jakarta.inject.Inject;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class XMLPatientsRepository {

    private final Configuration config;

    @Inject
    public XMLPatientsRepository(Configuration config) {
        this.config = config;
    }

    private XMLPatientsModel load() {
        Path xmlFile = Paths.get(config.getProperty("xmlPatientsPath"));
        try (InputStream in = Files.newInputStream(xmlFile)) {
            JAXBContext context = JAXBContext.newInstance(XMLPatientsModel.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            return (XMLPatientsModel) unmarshaller.unmarshal(in);
        } catch (IOException | JAXBException e) {
            Logger.getLogger(XMLPatientsRepository.class.getName()).log(Level.SEVERE, null, e);
            throw new DatabaseError(Constants.XML_ERROR);
        }
    }

    private void write(XMLPatientsModel model) {
        Path xmlFile = Paths.get(config.getProperty("xmlPatientsPath"));
        try (OutputStream out = Files.newOutputStream(xmlFile)) {
            JAXBContext context = JAXBContext.newInstance(XMLPatientsModel.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            marshaller.marshal(model, out);
        } catch (IOException | JAXBException e) {
            Logger.getLogger(XMLPatientsRepository.class.getName()).log(Level.SEVERE, null, e);
            throw new DatabaseError(Constants.XML_ERROR);
        }
    }

    public void save(Patient patient, List<MedicalRecord> records, List<Appointment> appointments, List<PatientPayment> payments) {
        XMLPatientsModel model = load();
        removeById(model, patient.getId());
        model.getPatients().add(new XMLPatient(patient.getId(), patient.getName(), patient.getBirthDate(),
                patient.getPhone(), records, appointments, payments));
        write(model);
    }

    public XMLPatient get(int patientId) {
        return load().getPatients().stream()
                .filter(p -> p.getId() == patientId)
                .findFirst()
                .orElseThrow(() -> new DatabaseError(Constants.NO_PATIENT_ERROR));
    }

    public void delete(int patientId) {
        XMLPatientsModel model = load();
        removeById(model, patientId);
        write(model);
    }

    private void removeById(XMLPatientsModel model, int patientId) {
        model.getPatients().removeIf(p -> p.getId() == patientId);
    }
}
