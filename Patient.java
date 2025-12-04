import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;


public class Patient extends Person {

    private int patientId;
    
    //  we just need a list of records.
    private ArrayList<MedicalRecord> medicalHistory;

    // TreeMap is used for Appointments to keep them automatically sorted by Date.
    private TreeMap<String, Appointment> appointments;
    public Patient(int patientId, String name, String email, String phone) {
        
        super(name, email, phone);
        this.patientId = patientId;
        this.medicalHistory = new ArrayList<>();
        this.appointments = new TreeMap<>();
    }

    // Getters
    public int getPatientId() {
        return patientId;
    }

    // Add a medical record to the list
    public void addMedicalRecord(MedicalRecord record) {
        medicalHistory.add(record);
    }
    // Add an appointment to the map
    public void addAppointment(Appointment appt) {
        appointments.put(appt.getDate(), appt);
    }
    // Return a COPY of the history 
    public List<MedicalRecord> getMedicalHistory() {
        return new ArrayList<>(medicalHistory);
    }
    public TreeMap<String, Appointment> getAppointments() {
        return appointments;
    }

    @Override
    public String toString() {
        return "ID: " + patientId + " | " + super.toString();
    }
}