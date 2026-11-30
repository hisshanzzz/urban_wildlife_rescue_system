package model;

public class Bird extends Animal {
    public Bird(Condition condition, int count) {
        super(AnimalType.BIRD, condition, count);
    }

    @Override
    public int getRiskWeight() {
        return 1;
    }

    @Override
    public String describe() {
        return "Bird. " + super.describe();
    }
}