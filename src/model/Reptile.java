package model;

public class Reptile extends Animal {
    public Reptile(Condition condition, int count) {
        super(AnimalType.REPTILE, condition, count);
    }

    @Override
    public String describe() {
        return "Reptile. " + super.describe();
    }
}