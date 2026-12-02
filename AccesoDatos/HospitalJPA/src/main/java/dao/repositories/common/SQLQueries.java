package dao.repositories.common;

public class SQLQueries {


    //patient queries
    public static final String GET_ALL_PATIENTS = "SELECT p.*, c.user_id, c.username, c.password FROM patients p LEFT JOIN credentials c ON p.patient_id = c.patient_id";
    public static final String INSERT_PATIENT_WITH_AUTO_ID = "INSERT INTO patients (name, date_of_birth, phone) VALUES (?, ?, ?)";
    public static final String UPDATE_PATIENT = "UPDATE patients SET name = ?, date_of_birth = ?, phone = ? WHERE patient_id = ?";
    public static final String DELETE_PATIENT = "DELETE FROM patients WHERE patient_id = ?";


    //doctor queries
    public static final String GET_ALL_DOCTORS = "SELECT * FROM doctors";

    //credential queries
    public static final String GET_CREDENTIAL_BY_USERNAME = "SELECT * FROM credentials WHERE username = ?";
    public static final String INSERT_CREDENTIAL = "INSERT INTO credentials (username, password, patient_id) VALUES (?, ?,?)";
    public static final String DELETE_CREDENTIALS_BY_PATIENT = "DELETE FROM credentials WHERE patient_id = ?";

    //medical record queries
    public static final String GET_MEDICAL_RECORDS_BY_PATIENT = "SELECT mr.*, pm.medication_name, pm.dosage FROM medical_records mr LEFT JOIN prescribed_medications pm ON mr.record_id = pm.record_id WHERE mr.patient_id = ?";
    public static final String INSERT_MEDICAL_RECORD = "INSERT INTO medical_records (patient_id, doctor_id, diagnosis, admission_date) VALUES (?, ?, ?, ?)";
    public static final String UPDATE_MEDICAL_RECORD = "UPDATE medical_records SET patient_id = ?, doctor_id = ?, diagnosis = ?, admission_date = ? WHERE record_id = ?";
    public static final String DELETE_MEDICAL_RECORD = "DELETE FROM medical_records WHERE record_id = ?";

    //prescribed medication queries
    public static final String GET_PRESCRIBED_MEDICATIONS_BY_RECORD = "SELECT * FROM prescribed_medications WHERE record_id = ?";
    public static final String INSERT_PRESCRIBED_MEDICATION = "INSERT INTO prescribed_medications (record_id, medication_name, dosage) VALUES (?, ?, ?)";
    public static final String DELETE_PRESCRIBED_MEDICATIONS_BY_RECORD = "DELETE FROM prescribed_medications WHERE record_id = ?";
    public static final String DELETE_MEDICATIONS_PATIENT = "DELETE FROM prescribed_medications WHERE record_id IN (SELECT record_id FROM medical_records WHERE patient_id = ?)";

    //queries by patient id
    public static final String  DELETE_MEDRECORDS_PATIENT= "DELETE FROM medical_records WHERE patient_id = ?";
    public static final String DELETE_APPOINTMENTS_PATIENT="DELETE FROM appointments WHERE patient_id = ?";
    public static final String DELETE_PAYMENTS_PATIENT="DELETE FROM patient_payments WHERE patient_id = ?";

    public static final String GET_APPOINTMENTS_BY_PATIENT = "SELECT * FROM appointments WHERE patient_id = ?";
    public static final String GET_PAYMENTS_BY_PATIENT = "SELECT * FROM patient_payments WHERE patient_id = ?";
    public static final String INSERT_PATIENT_WITH_ID = "INSERT INTO patients (patient_id, name, date_of_birth, phone) VALUES (?, ?, ?, ?)";
    public static final String INSERT_APPOINTMENT = "INSERT INTO appointments (patient_id, doctor_id, appointment_date) VALUES (?, ?, ?)";
    public static final String INSERT_PAYMENT = "INSERT INTO patient_payments (patient_id, amount, payment_date) VALUES (?, ?, ?)";












}
