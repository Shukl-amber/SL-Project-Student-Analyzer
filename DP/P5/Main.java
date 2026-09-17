public class Main {
    public static void main(String[] args) {
        Patient outpatient = new PatientBuilder("P101", "Aarav Sharma", 28)
                .setPatientType("Outpatient")
                .setBloodGroup("B+")
                .setAllergies("Pollen")
                .setEmergencyContact("+91 9876543210")
                .build();

        Patient inpatient = new PatientBuilder("P102", "Riya Patel", 45)
                .setPatientType("Inpatient")
                .setInsuranceDetails("Star Health Gold - Policy #88231")
                .setRoomType("Private Deluxe - Room 302")
                .setBloodGroup("A+")
                .setMedicalHistory("Type 2 Diabetes, Hypertension")
                .setEmergencyContact("+91 9123456780")
                .build();

        Patient emergencyPatient = new PatientBuilder("P103", "Kabir Khan", 32)
                .setPatientType("Emergency")
                .setBloodGroup("O-")
                .setAllergies("Penicillin")
                .setEmergencyContact("+91 9988776655")
                .setMedicalHistory("Acute Asthma")
                .build();

        System.out.println("==================================================");
        System.out.println("   HOSPITAL MANAGEMENT SYSTEM - PATIENT RECORDS   ");
        System.out.println("==================================================");

        System.out.println("\n[1] OUTPATIENT RECORD (Created using Builder):");
        outpatient.displayPatientDetails();

        System.out.println("\n[2] INPATIENT RECORD (Created using Builder):");
        inpatient.displayPatientDetails();

        System.out.println("\n[3] EMERGENCY PATIENT RECORD (Created using Builder):");
        emergencyPatient.displayPatientDetails();

        System.out.println("\n==================================================");
        System.out.println("   PROTOTYPE PATTERN DEMONSTRATION (CLONING)      ");
        System.out.println("==================================================");

        System.out.println("\n--- Original Inpatient Record (Before Cloning) ---");
        inpatient.displayPatientDetails();

        Patient clonedPatient = inpatient.clonePatient();
        clonedPatient.setPatientId("P104");
        clonedPatient.setName("Rohan Patel");
        clonedPatient.setAge(18);
        clonedPatient.setRoomType("Semi-Private - Room 205");

        System.out.println("\n--- Cloned Patient Record (Modified for Family Member) ---");
        clonedPatient.displayPatientDetails();

        System.out.println("\n--- Verifying Original Inpatient Record Remains Unchanged ---");
        inpatient.displayPatientDetails();
    }
}
