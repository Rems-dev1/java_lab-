// This is the abstract class representing a generic Person.
// It holds common details like name, email, and phone number.
// "abstract" means we cannot create a Person object directly; we must create a Patient or Doctor.
public abstract class Person {
    
    // Protected variables so child classes (Patient, Doctor) can access them directly if needed
    protected String name;
    protected String email;
    protected String phoneNumber;

    // Constructor to initialize the Person's details
    public Person(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // --- Getters and Setters (to access and update private data) ---

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // A simple toString method to print person details easily
    @Override
    public String toString() {
        return "Name: " + name + ", Email: " + email + ", Phone: " + phoneNumber;
    }
}