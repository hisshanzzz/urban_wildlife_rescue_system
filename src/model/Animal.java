package model;

public class Animal {
    private AnimalType type;
    private Condition condition;
    private int count;

    public Animal(AnimalType type, Condition condition, int count) {
        this.type = type;
        this.condition = condition;
        this.count = count;
    }

    public AnimalType getType() {
        return type;
    }

    public Condition getCondition() {
        return condition;
    }

    public int getCount() {
        return count;
    }

    public int getRiskWeight() {
        return 1;
    }

    public String describe() {
        return type + ", " + condition + ", count " + count;
    }
}