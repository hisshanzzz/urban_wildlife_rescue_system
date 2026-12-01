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
import model.Animal;
import model.AnimalType;
import model.Bird;
import model.Condition;
import model.Equipment;
import model.IncidentStatus;
import model.Priority;
import model.RescueIncident;
import model.RescueTeam;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class RescueCoordinator {
    public static final String INCIDENTS = "data/incidents.csv";
    public static final String TEAMS = "data/teams.csv";

    private final IncidentManager manager;
    private final Object lock;

    public RescueCoordinator() {
        this(INCIDENTS, TEAMS);
    }

    public RescueCoordinator(String incidentPath, String teamPath) {
        this.manager = new IncidentManager(incidentPath, teamPath);
        this.lock = new Object();
    }

    public void load() throws FileOperationException, InvalidCsvDataException, InvalidTeamException,
            InvalidAnimalTypeException, MissingLocationException, InvalidPriorityException {
        synchronized (lock) {
            manager.load();
        }
    }

    public RescueIncident reportIncident(Animal animal, String location, boolean immediateDanger,
                                         String specialRequirement, String reporterContact,
                                         int environmentalRisk)
            throws MissingLocationException, InvalidPriorityException, DuplicateIncidentException,
            InvalidAnimalTypeException {
        synchronized (lock) {
            return manager.reportIncident(animal, location, immediateDanger, specialRequirement,
                    reporterContact, environmentalRisk);
        }
    }

    public RescueIncident viewIncident(String incidentId) throws RescueException {
        synchronized (lock) {
            for (RescueIncident incident : manager.getIncidents()) {
                if (incident.getIncidentId().equals(incidentId)) {
                    return incident;
                }
            }
        }
        throw new RescueException("Incident " + incidentId + " was not found");
    }

    public Priority assessPriority(String incidentId) throws RescueException {
        synchronized (lock) {
            return manager.reassess(incidentId);
        }
    }

    public RescueTeam registerTeam(String teamId, int maxIncidents) throws InvalidTeamException {
        synchronized (lock) {
            for (RescueTeam team : manager.getTeams()) {
                if (team.getTeamId().equalsIgnoreCase(teamId)) {
                    throw new InvalidTeamException("Team " + teamId + " already exists");
                }
            }
            RescueTeam team = new RescueTeam(teamId, maxIncidents);
            manager.getTeams().add(team);
            return team;
        }
    }

    public void addTeamAnimal(String teamId, AnimalType type) throws InvalidTeamException {
        synchronized (lock) {
            requireTeam(teamId).addAnimalType(type);
        }
    }

    public void addTeamSkill(String teamId, String skill) throws InvalidTeamException {
        synchronized (lock) {
            requireTeam(teamId).addSkill(skill);
        }
    }

    public void addTeamEquipment(String teamId, String equipmentName) throws InvalidTeamException {
        synchronized (lock) {
            requireTeam(teamId).addEquipment(new Equipment(equipmentName));
        }
    }

    public void addTeamMember(String teamId, String member) throws InvalidTeamException {
        synchronized (lock) {
            requireTeam(teamId).addMember(member);
        }
    }

    public List<RescueTeam> searchTeams(String incidentId) throws RescueException {
        synchronized (lock) {
            return manager.findTeams(incidentId);
        }
    }

    public void assignTeam(String incidentId, String teamId) throws RescueException, MissingEquipmentException,
            TeamUnavailableException, InvalidTeamException {
        synchronized (lock) {
            manager.assignTeam(incidentId, teamId);
        }
    }

    public void updateStatus(String incidentId, IncidentStatus status) throws RescueException,
            TeamUnavailableException {
        synchronized (lock) {
            manager.updateStatus(incidentId, status);
        }
    }

    public void save() throws FileOperationException {
        synchronized (lock) {
            manager.save();
        }
    }

    public void writeReport(String path) throws FileOperationException {
        synchronized (lock) {
            manager.writeReport(path);
        }
    }

    public List<RescueIncident> getIncidents() {
        synchronized (lock) {
            return new ArrayList<>(manager.getIncidents());
        }
    }

    public List<RescueTeam> getTeams() {
        synchronized (lock) {
            return new ArrayList<>(manager.getTeams());
        }
    }

    public List<String> runConcurrencyDemo() throws FileOperationException, InvalidCsvDataException,
            InvalidTeamException, InvalidAnimalTypeException, MissingLocationException, InvalidPriorityException,
            InterruptedException {
        Path demoIncidents = Path.of("data", "demo_incidents.csv");
        Path demoTeams = Path.of("data", "demo_teams.csv");
        try {
            Files.createDirectories(Path.of("data"));
            Files.copy(Path.of(INCIDENTS), demoIncidents, StandardCopyOption.REPLACE_EXISTING);
            Files.copy(Path.of(TEAMS), demoTeams, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileOperationException("Could not copy the real files for the demo");
        }

        IncidentManager demo = new IncidentManager(demoIncidents.toString(), demoTeams.toString());
        demo.load();
        Object demoLock = new Object();
        List<String> lines = new ArrayList<>();
        PriorityCalculator calculator = new PriorityCalculator();
        TeamMatcher matcher = new TeamMatcher();

        Thread reporting = new Thread(() -> {
            try {
                synchronized (demoLock) {
                    RescueIncident created = demo.reportIncident(
                            new Bird(Condition.INJURED, 1), "Colombo", true, "carrier", "0700000000", 2);
                    lines.add("Reported " + created.getIncidentId() + " " + created.getPriority());
                }
            } catch (Exception e) {
                lines.add("Reporting failed: " + e.getMessage());
            }
        });

        Thread scoring = new Thread(() -> {
            List<RescueIncident> snapshot;
            synchronized (demoLock) {
                snapshot = new ArrayList<>(demo.getIncidents());
            }
            for (RescueIncident incident : snapshot) {
                calculator.assess(incident);
            }
            synchronized (demoLock) {
                lines.add("Scored " + snapshot.size() + " rescues");
            }
        });

        Thread searching = new Thread(() -> {
            List<RescueIncident> snapshot;
            List<RescueTeam> teams;
            synchronized (demoLock) {
                snapshot = new ArrayList<>(demo.getIncidents());
                teams = new ArrayList<>(demo.getTeams());
            }
            int matches = 0;
            for (RescueIncident incident : snapshot) {
                matches += matcher.findSuitableTeams(incident, teams).size();
            }
            synchronized (demoLock) {
                lines.add("Team search finished, " + matches + " matches");
            }
        });

        reporting.start();
        scoring.start();
        searching.start();
        reporting.join();
        scoring.join();
        searching.join();
        return lines;
    }

    private RescueTeam requireTeam(String teamId) throws InvalidTeamException {
        for (RescueTeam team : manager.getTeams()) {
            if (team.getTeamId().equalsIgnoreCase(teamId)) {
                return team;
            }
        }
        throw new InvalidTeamException("Team " + teamId + " was not found");
    }
}
