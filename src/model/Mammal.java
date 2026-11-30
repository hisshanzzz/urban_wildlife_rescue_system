package model;

public class Mammal extends Animal {
    public Mammal(Condition condition, int count) {
        super(AnimalType.MAMMAL, condition, count);
    }

    @Override
    public int getRiskWeight() {
        return 2;
    }

    @Override
    public String describe() {
        return "Mammal. " + super.describe();
    }
}