package model;

import exception.InvalidTeamException;
import exception.TeamUnavailableException;

import java.util.ArrayList;
import java.util.List;

public class RescueTeam {
    private String teamId;
    private List<String> members;
    private List<AnimalType> animalTypes;
    private List<String> skills;
    private List<Equipment> equipment;
    private TeamStatus status;
    private int maxIncidents;
    private int currentIncidents;

    public RescueTeam(String teamId, int maxIncidents) throws InvalidTeamException {
        if (teamId == null || teamId.trim().isEmpty()) {
            throw new InvalidTeamException("Team id is missing");
        }
        if (maxIncidents < 1) {
            throw new InvalidTeamException("Team must be able to take at least one incident");
        }
        this.teamId = teamId.trim();
        this.maxIncidents = maxIncidents;
        this.members = new ArrayList<>();
        this.animalTypes = new ArrayList<>();
        this.skills = new ArrayList<>();
        this.equipment = new ArrayList<>();
        this.status = TeamStatus.AVAILABLE;
        this.currentIncidents = 0;
    }

    public void addMember(String member) {
        members.add(member);
    }

    public void addAnimalType(AnimalType type) {
        animalTypes.add(type);
    }

    public void addSkill(String skill) {
        skills.add(skill);
    }

    public void addEquipment(Equipment item) {
        equipment.add(item);
    }

    public boolean canHandle(AnimalType type) {
        return animalTypes.contains(type);
    }

    public boolean hasEquipment(String equipmentName) {
        for (Equipment item : equipment) {
            if (item.getName().equalsIgnoreCase(equipmentName)) {
                return true;
            }
        }
        return false;
    }

    public boolean isFree() {
        return status == TeamStatus.AVAILABLE && currentIncidents < maxIncidents;
    }

    public void takeIncident() throws TeamUnavailableException {
        if (!isFree()) {
            throw new TeamUnavailableException("Team " + teamId + " cannot take another incident");
        }
        currentIncidents++;
        if (currentIncidents >= maxIncidents) {
            status = TeamStatus.ASSIGNED;
        }
    }

    public void finishIncident() {
        if (currentIncidents > 0) {
            currentIncidents--;
        }
        if (currentIncidents < maxIncidents && status == TeamStatus.ASSIGNED) {
            status = TeamStatus.AVAILABLE;
        }
    }

    public String getTeamId() {
        return teamId;
    }

    public List<String> getMembers() {
        return members;
    }

    public List<AnimalType> getAnimalTypes() {
        return animalTypes;
    }

    public List<String> getSkills() {
        return skills;
    }

    public List<Equipment> getEquipment() {
        return equipment;
    }

    public TeamStatus getStatus() {
        return status;
    }

    public void setStatus(TeamStatus status) {
        this.status = status;
    }

    public void setCurrentIncidents(int currentIncidents) {
        this.currentIncidents = currentIncidents;
    }

    public int getMaxIncidents() {
        return maxIncidents;
    }

    public int getCurrentIncidents() {
        return currentIncidents;
    }

    public String describe() {
        return teamId + " [" + status + "] " + currentIncidents + "/" + maxIncidents;
    }
}
