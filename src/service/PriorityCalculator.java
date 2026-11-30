package service;

import model.Priority;
import model.RescueIncident;

public class PriorityCalculator {

    public int calculateScore(RescueIncident incident) {
        int score = incident.getAnimal().getCondition().getWeight() * 10;
        if (incident.isImmediateDanger()) {
            score += 30;
        }
        int animals = incident.getAnimal().getCount();
        if (animals > 5) {
            animals = 5;
        }
        score += animals * 4;
        score += incident.getEnvironmentalRisk() * 5;
        score += incident.getAnimal().getRiskWeight();
        return score;
    }

    public Priority categorise(int score) {
        if (score >= 60) {
            return Priority.CRITICAL;
        }
        if (score >= 40) {
            return Priority.HIGH;
        }
        if (score >= 25) {
            return Priority.MEDIUM;
        }
        return Priority.LOW;
    }

    public Priority assess(RescueIncident incident) {
        int score = calculateScore(incident);
        incident.setScore(score);
        incident.setPriority(categorise(score));
        return incident.getPriority();
    }
}
