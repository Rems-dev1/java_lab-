import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.TreeMap;


// this is main class that manages everything
public class ClinicManagementSystem implements FileOperations, ReportGenerator {

  
    //here am using hashmap to fast lookup patients using their unique ID
    private HashMap<Integer, Patient> patients;

  
    // arraylist used to store list of doctors
    private ArrayList<Doctor> doctors;
    private TreeMap<String, ArrayList<Appointment>> appointmentsByDate; // to keep appointments automatically
    private static int nextPatientId = 1001; // for giving id automatically
    
   
    private Scanner input; 

    public ClinicManagementSystem() {
        this.patients = new HashMap<>();
        this.doctors = new ArrayList<>();
        this.appointmentsByDate = new TreeMap<>();
        this.input = new Scanner(System.in); 
        
       
        doctors.add(new Doctor("Dr. Amponsah", "amponsah@clinic.com", "020000001"));
        doctors.add(new Doctor("Dr. Nyarko", "nyarko@clinic.com", "020000002"));
    }
    


    // adding patients
    public void addPatient(String name, String email, String phone) {
        Patient newPatient = new Patient(nextPatientId, name, email, phone);
        patients.put(nextPatientId, newPatient); //puts the patient in the map
        
        System.out.println("Patient added successfully. ID: " + nextPatientId);
        nextPatientId++; // here we increment the ID for the next patient
    }

    // Method to schedule an appointment
    public void scheduleAppointment(int patientId, String date, String time, String doctorName, String type) {
       
        if (!patients.containsKey(patientId)) {
            System.out.println("Patient ID not found. Please add the patient first.");
            return;
        }

        Appointment appt = new Appointment(patientId, date, time, doctorName, type);

        Patient p = patients.get(patientId);
        p.addAppointment(appt);

        if (!appointmentsByDate.containsKey(date)) {
            appointmentsByDate.put(date, new ArrayList<>());
        }
        // Get the list for that date and add the appointment
        appointmentsByDate.get(date).add(appt);

        System.out.println("Appointment scheduled successfully.");
    }
    
    //this can be used to find the patient
    public Patient findPatient(int id) {
        return patients.get(id);
    }

    // for the interfaces

    @Override
    public String generatePatientReport(int patientId) {
        if (!patients.containsKey(patientId)) {
            return "Patient not found.";
        }
        
        Patient p = patients.get(patientId);
        StringBuilder report = new StringBuilder();
        
        report.append("   PATIENT REPORT \n");
        report.append(p.toString()).append("\n");
        report.append("   Medical History   \n");
        
        // Check if history is empty
        if (p.getMedicalHistory().isEmpty()) {
            report.append("No medical records found.\n");
        } else {
            for (MedicalRecord rec : p.getMedicalHistory()) {
                report.append(rec.toString()).append("\n");
            }
        }
        
        // Add Appointments for completeness
        report.append("Upcoming Appointments \n");
        if (p.getAppointments().isEmpty()) {
            report.append("No appointments scheduled.\n");
        } else {
            for (Appointment appt : p.getAppointments().values()) {
                report.append(appt.toString()).append("\n");
            }
        }
        
        return report.toString();
    }

    @Override
    public String generateDailyAppointments(String date) {
        StringBuilder report = new StringBuilder();
        report.append("APPOINTMENTS FOR ").append(date).append(" .\n");
        
        // Check if we have appointments for this date
        if (appointmentsByDate.containsKey(date)) {
            ArrayList<Appointment> dailyList = appointmentsByDate.get(date);
            for (Appointment appt : dailyList) {
              
                Patient p = patients.get(appt.getPatientId());
                String patientName = (p != null) ? p.getName() : "Unknown Patient";
                
                report.append(appt.getTime())
                      .append(" Patient: ").append(patientName)
                      .append(" (ID: ").append(appt.getPatientId()).append(")")
                      .append(" Dr. ").append(appt.getDoctorName())
                      .append(" Type: ").append(appt.getType())
                      .append("\n");
            }
        } else {
            report.append("No appointments scheduled for this date.\n");
        }
        
        return report.toString();
    }
// interfaces for file operations

    @Override
    public void saveToFile(String filename) throws IOException {
   
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Patient p : patients.values()) {
               
                writer.println(p.getPatientId() + "," + p.getName() + "," + p.getEmail() + "," + p.getPhoneNumber());
            }
        }
        System.out.println("Data saved successfully to " + filename);
    }

    @Override
    public void loadFromFile(String filename) throws IOException {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("File is not found: " + filename + ". Starting with empty patient records.");
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                // Split the line by comma
                String[] parts = line.split(",");
                
                if (parts.length == 4) {
                    try {
                        int id = Integer.parseInt(parts[0].trim());
                        String name = parts[1].trim();
                        String email = parts[2].trim();
                        String phone = parts[3].trim();
                        
                        Patient p = new Patient(id, name, email, phone);
                        patients.put(id, p);
                        
                        // Update the ID counter so we don't reuse IDs
                        if (id >= nextPatientId) {
                            nextPatientId = id + 1;
                        }
                    } catch (NumberFormatException e) {
                         System.out.println("Error reading patient ID in file: " + line);
                    }
                }
            }
        }
        System.out.println("Data loaded successfully from " + filename);
    }
    
    // Helper to load appointments specifically
    public void loadAppointmentsFromFile(String filename) throws IOException {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("appointments file not found: " + filename + ".");
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                
                // Expected format: ID,Date,Time,Doctor,Type
                if (parts.length == 5) {
                    try {
                        int id = Integer.parseInt(parts[0].trim());
                        String date = parts[1].trim();
                        String time = parts[2].trim();
                        String doc = parts[3].trim();
                        String type = parts[4].trim();
                        
                        // Schedule the appointment (this adds it to both the patient and the system schedule)
                        // We check if the patient exists before scheduling
                        if (patients.containsKey(id)) {
                             scheduleAppointment(id, date, time, doc, type);
                        } else {
                             System.out.println("Skipping appointment for unknown Patient ID: " + id);
                        }
                       
                    } catch (NumberFormatException e) {
                         System.out.println("Error reading appointment ID in file: " + line);
                    }
                }
            }
        }
        System.out.println("Appointments loaded successfully from " + filename);
    }

    // this is the main menu

  
    public static void main(String[] args) {
        ClinicManagementSystem clinic = new ClinicManagementSystem();
        boolean running = true;

        System.out.println("Welcome to Nantembea Health Clinic System");

        while (running) {
            System.out.println("\n    MAIN MENU   ");
            System.out.println("1. Add New Patient");
            System.out.println("2. Schedule Appointment");
            System.out.println("3. Generate Patient Report");
            System.out.println("4. Generate Daily Appointment Report");
            System.out.println("5. Save Data to File (Patients only)");
            System.out.println("6. Load Data from File (Patients & Appointments)");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");

            
            try {
                int choice = clinic.input.nextInt();
                clinic.input.nextLine(); 

                switch (choice) {
                    case 1:
                        System.out.print("Enter Name: ");
                        String name = clinic.input.nextLine();
                        System.out.print("Enter Email: ");
                        String email = clinic.input.nextLine();
                        System.out.print("Enter Phone: ");
                        String phone = clinic.input.nextLine();
                        clinic.addPatient(name, email, phone);
                        break;

                    case 2:
                        System.out.print("Enter Patient ID: ");
                        int id = clinic.input.nextInt();
                        clinic.input.nextLine(); 
                        System.out.print("Enter Date (YYYY-MM-DD): ");
                        String date = clinic.input.nextLine();
                        System.out.print("Enter Time (HH:MM): ");
                        String time = clinic.input.nextLine();
                        System.out.print("Enter Doctor Name (Dr. Amponsah or Dr. Nyarko): ");
                        String doc = clinic.input.nextLine();
                        System.out.print("Enter Type (e.g., Checkup, Vaccination): ");
                        String type = clinic.input.nextLine();
                        
                        clinic.scheduleAppointment(id, date, time, doc, type);
                        break;

                    case 3:
                        System.out.print("Enter Patient ID: ");
                        int pId = clinic.input.nextInt();
                        clinic.input.nextLine(); // fix newline
                        System.out.println(clinic.generatePatientReport(pId));
                        break;

                    case 4:
                        System.out.print("Enter Date (YYYY-MM-DD): ");
                        String rDate = clinic.input.nextLine();
                        System.out.println(clinic.generateDailyAppointments(rDate));
                        break;

                    case 5:
                        clinic.saveToFile("patients.txt");
                        break;

                    case 6:
                       
                        clinic.loadFromFile("patients.txt"); 
                        clinic.loadAppointmentsFromFile("appointments.txt");
                        break;

                    case 7:
                        running = false;
                        System.out.println("thank you! we are closing the system!.");
                        break;

                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Error: Invalid input type. Please enter a number for the choice or ID.");
                clinic.input.nextLine(); // Clear scanner buffer
            } catch (IOException e) {
                System.out.println("A file error occurred: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        clinic.input.close();
    }
}