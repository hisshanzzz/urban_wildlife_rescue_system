package service;

import model.Condition;
import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.List;

public class TeamMatcher {

    public String reasonNotEligible(RescueIncident incident, RescueTeam team) {
        if (!team.isFree()) {
            return "Team " + team.getTeamId() + " is not free";
        }
        if (!team.canHandle(incident.getAnimal().getType())) {
            return "Team " + team.getTeamId() + " does not handle " + incident.getAnimal().getType();
        }
        String requirement = incident.getSpecialRequirement();
        if (requirement != null && !requirement.trim().isEmpty()
                && !team.hasEquipment(requirement)) {
            return "Team " + team.getTeamId() + " lacks the required equipment";
        }
        if (incident.getAnimal().getCondition() == Condition.INJURED
                && !hasSkill(team, "first aid")) {
            return "Team " + team.getTeamId() + " lacks first aid";
        }
        if (incident.getAnimal().getCondition() == Condition.TRAPPED
                && !hasSkill(team, "trapped rescue")) {
            return "Team " + team.getTeamId() + " lacks trapped rescue";
        }
        if (needsClimbing(requirement) && !hasSkill(team, "climbing")) {
            return "Team " + team.getTeamId() + " lacks climbing";
        }
        return null;
    }

    public boolean isEligible(RescueIncident incident, RescueTeam team) {
        return reasonNotEligible(incident, team) == null;
    }

    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> teams) {
        List<RescueTeam> result = new ArrayList<>();
        for (RescueTeam team : teams) {
            if (isEligible(incident, team)) {
                result.add(team);
            }
        }
        result.sort((first, second) -> {
            int byLoad = Integer.compare(first.getCurrentIncidents(), second.getCurrentIncidents());
            if (byLoad != 0) {
                return byLoad;
            }
            return first.getTeamId().compareTo(second.getTeamId());
        });
        return result;
    }

    private boolean hasSkill(RescueTeam team, String skill) {
        for (String current : team.getSkills()) {
            if (current.equalsIgnoreCase(skill)) {
                return true;
            }
        }
        return false;
    }

    private boolean needsClimbing(String requirement) {
        if (requirement == null) {
            return false;
        }
        String text = requirement.toLowerCase();
        return text.contains("climb") || text.contains("ladder");
    }
}
