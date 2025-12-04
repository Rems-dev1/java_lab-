// This class represents a record for a patient.
public class MedicalRecord {
    private String date; 
    private String description; 

    public MedicalRecord(String date, String description) {
        this.date = date;
        this.description = description;
    }

    // Getter methods
    public String getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "Date: " + date + " | Note: " + description;
    }
}