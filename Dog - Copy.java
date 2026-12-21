public class Dog extends Pet {
    public Dog(String id, String name, int age) {
        super(id, name, age);
    }
    public String getSpecies() { return "Dog"; }

    public String getDetails() {
        return super.getDetails() + " [Canine]";
    }
}