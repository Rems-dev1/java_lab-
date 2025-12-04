// This Interface defines methods for generating reports.
public interface ReportGenerator {
    String generatePatientReport(int patientId);
    String generateDailyAppointments(String date);
}