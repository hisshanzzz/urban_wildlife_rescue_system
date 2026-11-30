package model;

import exception.InvalidPriorityException;
import exception.MissingLocationException;

public class RescueIncident {
    private String incidentId;
    private Animal animal;
    private String location;
    private boolean immediateDanger;
    private String specialRequirement;
    private String reporterContact;
    private int environmentalRisk;
    private int score;
    private IncidentStatus status;
    private Priority priority;
    private String assignedTeamId;

    public RescueIncident(String incidentId, Animal animal, String location,
                          boolean immediateDanger, String specialRequirement,
                          String reporterContact, int environmentalRisk)
            throws MissingLocationException, InvalidPriorityException {
        if (location == null || location.trim().isEmpty()) {
            throw new MissingLocationException("Location is missing");
        }
        if (environmentalRisk < 1 || environmentalRisk > 3) {
            throw new InvalidPriorityException("Environmental risk must be from 1 to 3");
        }
        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location.trim();
        this.immediateDanger = immediateDanger;
        this.specialRequirement = specialRequirement;
        this.reporterContact = reporterContact;
        this.environmentalRisk = environmentalRisk;
        this.score = 0;
        this.status = IncidentStatus.REPORTED;
        this.priority = null;
        this.assignedTeamId = null;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public String getSpecialRequirement() {
        return specialRequirement;
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public int getEnvironmentalRisk() {
        return environmentalRisk;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public String getAssignedTeamId() {
        return assignedTeamId;
    }

    public void assignTeam(String teamId) {
        this.assignedTeamId = teamId;
        this.status = IncidentStatus.ASSIGNED;
    }

    public void setAssignedTeamId(String teamId) {
        if (teamId == null || teamId.trim().isEmpty()) {
            this.assignedTeamId = null;
        } else {
            this.assignedTeamId = teamId.trim();
        }
    }

    public String describe() {
        return incidentId + " at " + location + " [" + status + "]";
    }
}
