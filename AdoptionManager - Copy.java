import java.util.ArrayList;
import java.util.List;

public class AdoptionManager {
    private List<Pet> pets = new ArrayList<>();
    private List<AdoptionApplication> applications = new ArrayList<>();
    private int appIdCounter = 1;

    public void addPet(Pet pet) {
        pets.add(pet);
    }

    public List<Pet> getPets() { return pets; }
    public List<AdoptionApplication> getApplications() { return applications; }

    
    public Pet findPetById(String id) {
        for (Pet p : pets) {
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }


    public void submitApplication(Pet pet, String applicant, String phone) {
        if (!"Available".equals(pet.getStatus())) {
            throw new IllegalArgumentException("Pet is not available for adoption.");
        }
        String appId = "APP" + String.format("%03d", appIdCounter++);
        AdoptionApplication app = new AdoptionApplication(appId, pet, applicant, phone);
        applications.add(app);
        pet.setStatus("Pending"); 
    }

 
    public void approveApplication(AdoptionApplication app) {
        app.setStatus("Approved");
        app.getPet().setStatus("Adopted");
    }


    public void rejectApplication(AdoptionApplication app) {
        app.setStatus("Rejected");
        app.getPet().setStatus("Available");
    }
}