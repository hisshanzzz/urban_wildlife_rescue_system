package model;

public class Bird extends Animal {
    public Bird(Condition condition, int count) {
        super(AnimalType.BIRD, condition, count);
    }

    @Override
    public String describe() {
        return "Bird. " + super.describe();
    }
}