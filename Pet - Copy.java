public class Pet {
    private String id;
    private String name;
    private int age;
    private String status;

    public Pet(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.status = "Available";
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSpecies() {
        return "Pet";
    }

    public String getDetails() {
        return id + " | " + name + " (" + getSpecies() + ") - Age: " + age + " | Status: " + status;
    }
}