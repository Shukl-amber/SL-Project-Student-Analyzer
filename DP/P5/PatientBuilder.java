public class PatientBuilder {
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

    public PatientBuilder(String patientId, String name, int age) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
    }

    public PatientBuilder setPatientType(String patientType) {
        this.patientType = patientType;
        return this;
    }

    public PatientBuilder setInsuranceDetails(String insuranceDetails) {
        this.insuranceDetails = insuranceDetails;
        return this;
    }

    public PatientBuilder setRoomType(String roomType) {
        this.roomType = roomType;
        return this;
    }

    public PatientBuilder setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
        return this;
    }

    public PatientBuilder setAllergies(String allergies) {
        this.allergies = allergies;
        return this;
    }

    public PatientBuilder setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
        return this;
    }

    public PatientBuilder setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
        return this;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getPatientType() {
        return patientType;
    }

    public String getInsuranceDetails() {
        return insuranceDetails;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getAllergies() {
        return allergies;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public Patient build() {
        return new Patient(this);
    }
}
