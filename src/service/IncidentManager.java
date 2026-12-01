package service;

import exception.DuplicateIncidentException;
import exception.FileOperationException;
import exception.InvalidAnimalTypeException;
import exception.InvalidCsvDataException;
import exception.InvalidPriorityException;
import exception.InvalidTeamException;
import exception.MissingEquipmentException;
import exception.MissingLocationException;
import exception.RescueException;
import exception.TeamUnavailableException;
import io.FileManager;
import model.Animal;
import model.IncidentStatus;
import model.Priority;
import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.List;

public class IncidentManager {
    private final FileManager files;
    private final PriorityCalculator calculator;
    private final TeamMatcher matcher;
    private final List<RescueIncident> incidents;
    private final List<RescueTeam> teams;
    private final String incidentPath;
    private final String teamPath;

    public IncidentManager(String incidentPath, String teamPath) {
        this.files = new FileManager();
        this.calculator = new PriorityCalculator();
        this.matcher = new TeamMatcher();
        this.incidents = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.incidentPath = incidentPath;
        this.teamPath = teamPath;
    }

    public void load() throws FileOperationException, InvalidCsvDataException, InvalidTeamException,
            InvalidAnimalTypeException, MissingLocationException, InvalidPriorityException {
        incidents.clear();
        teams.clear();
        incidents.addAll(files.loadIncidents(incidentPath));
        teams.addAll(files.loadTeams(teamPath));
    }

    public RescueIncident reportIncident(Animal animal, String location, boolean immediateDanger,
                                         String specialRequirement, String reporterContact,
                                         int environmentalRisk)
            throws MissingLocationException, InvalidPriorityException, DuplicateIncidentException,
            InvalidAnimalTypeException {
        String id = nextId();
        if (findIncident(id) != null) {
            throw new DuplicateIncidentException("Incident " + id + " already exists");
        }
        RescueIncident incident = new RescueIncident(
                id, animal, location, immediateDanger, specialRequirement, reporterContact, environmentalRisk);
        incidents.add(incident);
        calculator.assess(incident);
        if (matcher.findSuitableTeams(incident, teams).isEmpty()) {
            incident.setStatus(IncidentStatus.PENDING_ASSIGNMENT);
        }
        return incident;
    }

    public Priority reassess(String incidentId) throws RescueException {
        return calculator.assess(requireIncident(incidentId));
    }

    public List<RescueTeam> findTeams(String incidentId) throws RescueException {
        return matcher.findSuitableTeams(requireIncident(incidentId), teams);
    }

    public void assignTeam(String incidentId, String teamId) throws RescueException, MissingEquipmentException,
            TeamUnavailableException, InvalidTeamException {
        RescueIncident incident = requireIncident(incidentId);
        RescueTeam team = requireTeam(teamId);
        String reason = matcher.reasonNotEligible(incident, team);
        if (reason != null) {
            if (reason.contains("equipment")) {
                throw new MissingEquipmentException(reason);
            }
            throw new TeamUnavailableException(reason);
        }
        team.takeIncident();
        incident.assignTeam(teamId);
    }

    public void updateStatus(String incidentId, IncidentStatus status) throws RescueException,
            TeamUnavailableException {
        RescueIncident incident = requireIncident(incidentId);
        if (status == IncidentStatus.COMPLETED && incident.getAssignedTeamId() != null) {
            RescueTeam team = findTeam(incident.getAssignedTeamId());
            if (team != null) {
                team.finishIncident();
            }
        }
        incident.setStatus(status);
    }

    public void save() throws FileOperationException {
        files.saveIncidents(incidentPath, incidents);
        files.saveTeams(teamPath, teams);
    }

    public void writeReport(String path) throws FileOperationException {
        files.writeReport(path, incidents);
    }

    public List<RescueIncident> getIncidents() {
        return incidents;
    }

    public List<RescueTeam> getTeams() {
        return teams;
    }

    private String nextId() {
        int highest = 1000;
        for (RescueIncident incident : incidents) {
            String id = incident.getIncidentId();
            if (id != null && id.startsWith("INC-")) {
                try {
                    int number = Integer.parseInt(id.substring(4));
                    if (number > highest) {
                        highest = number;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "INC-" + (highest + 1);
    }

    private RescueIncident requireIncident(String incidentId) throws RescueException {
        RescueIncident incident = findIncident(incidentId);
        if (incident == null) {
            throw new RescueException("Incident " + incidentId + " was not found");
        }
        return incident;
    }

    private RescueTeam requireTeam(String teamId) throws InvalidTeamException {
        RescueTeam team = findTeam(teamId);
        if (team == null) {
            throw new InvalidTeamException("Team " + teamId + " was not found");
        }
        return team;
    }

    private RescueIncident findIncident(String incidentId) {
        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equals(incidentId)) {
                return incident;
            }
        }
        return null;
    }

    private RescueTeam findTeam(String teamId) {
        for (RescueTeam team : teams) {
            if (team.getTeamId().equals(teamId)) {
                return team;
            }
        }
        return null;
    }
}
