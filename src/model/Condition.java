package model;

public enum Condition {
    INJURED(3),
    TRAPPED(2),
    DISPLACED(1),
    ABANDONED(1);

    private final int weight;

    Condition(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
