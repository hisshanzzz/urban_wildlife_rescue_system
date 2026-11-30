package model;

public class Reptile extends Animal {
    public Reptile(Condition condition, int count) {
        super(AnimalType.REPTILE, condition, count);
    }

    @Override
    public int getRiskWeight() {
        return 3;
    }

    @Override
    public String describe() {
        return "Reptile. " + super.describe();
    }
}