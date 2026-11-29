package model;

import exception.InvalidAnimalTypeException;

public class AnimalFactory {
    public static Animal create(AnimalType type, Condition condition, int count)
            throws InvalidAnimalTypeException {
        if (type == null) {
            throw new InvalidAnimalTypeException("Animal type is missing");
        }
        switch (type) {
            case BIRD:
                return new Bird(condition, count);
            case REPTILE:
                return new Reptile(condition, count);
            case MAMMAL:
                return new Mammal(condition, count);
            default:
                throw new InvalidAnimalTypeException("Unknown animal type");
        }
    }
}