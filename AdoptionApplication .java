public class AdoptionApplication {
    private String appId;
    private Pet pet;          
    private String applicant;
    private String phone;
    private String status;   

    public AdoptionApplication(String appId, Pet pet, String applicant, String phone) {
        this.appId = appId;
        this.pet = pet;
        this.applicant = applicant;
        this.phone = phone;
        this.status = "Pending";
    }

    public String getAppId() { return appId; }
    public Pet getPet() { return pet; }
    public String getApplicant() { return applicant; }
    public String getPhone() { return phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}