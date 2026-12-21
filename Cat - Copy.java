public class Cat extends Pet {
    public Cat(String id, String name, int age) {
        super(id, name, age);
    }

    public String getSpecies() { return "Cat"; }

    public String getDetails() {
        return super.getDetails() + " [Feline]";
    }
}