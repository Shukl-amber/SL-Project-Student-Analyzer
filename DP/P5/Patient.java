public class Patient implements PatientPrototype, Cloneable {
    private String patientId;
    private String name;
    private int age;
    private String patientType;
    private String insuranceDetails;
    private String roomType;
    private String bloodGroup;
    private String allergies;
    private String emergencyContact;
    private String medicalHistory;

    public Patient(PatientBuilder builder) {
        this.patientId = builder.getPatientId();
        this.name = builder.getName();
        this.age = builder.getAge();
        this.patientType = builder.getPatientType();
        this.insuranceDetails = builder.getInsuranceDetails();
        this.roomType = builder.getRoomType();
        this.bloodGroup = builder.getBloodGroup();
        this.allergies = builder.getAllergies();
        this.emergencyContact = builder.getEmergencyContact();
        this.medicalHistory = builder.getMedicalHistory();
    }

    public Patient(Patient source) {
        this.patientId = source.patientId;
        this.name = source.name;
        this.age = source.age;
        this.patientType = source.patientType;
        this.insuranceDetails = source.insuranceDetails;
        this.roomType = source.roomType;
        this.bloodGroup = source.bloodGroup;
        this.allergies = source.allergies;
        this.emergencyContact = source.emergencyContact;
        this.medicalHistory = source.medicalHistory;
    }

    @Override
    public Patient clonePatient() {
        return new Patient(this);
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPatientType() {
        return patientType;
    }

    public void setPatientType(String patientType) {
        this.patientType = patientType;
    }

    public String getInsuranceDetails() {
        return insuranceDetails;
    }

    public void setInsuranceDetails(String insuranceDetails) {
        this.insuranceDetails = insuranceDetails;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    public void displayPatientDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Patient ID        : " + (patientId != null ? patientId : "N/A"));
        System.out.println("Name              : " + (name != null ? name : "N/A"));
        System.out.println("Age               : " + age);
        System.out.println("Patient Category  : " + (patientType != null ? patientType : "N/A"));
        System.out.println("Insurance Details : " + (insuranceDetails != null ? insuranceDetails : "None"));
        System.out.println("Room Type         : " + (roomType != null ? roomType : "None"));
        System.out.println("Blood Group       : " + (bloodGroup != null ? bloodGroup : "Unknown"));
        System.out.println("Allergies         : " + (allergies != null ? allergies : "None"));
        System.out.println("Emergency Contact : " + (emergencyContact != null ? emergencyContact : "None"));
        System.out.println("Medical History   : " + (medicalHistory != null ? medicalHistory : "None"));
        System.out.println("----------------------------------------");
    }
}
