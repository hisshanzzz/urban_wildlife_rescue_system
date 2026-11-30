package io;

import exception.FileOperationException;
import exception.InvalidAnimalTypeException;
import exception.InvalidCsvDataException;
import exception.InvalidPriorityException;
import exception.InvalidTeamException;
import exception.MissingLocationException;
import model.Animal;
import model.AnimalFactory;
import model.AnimalType;
import model.Condition;
import model.Equipment;
import model.IncidentStatus;
import model.Priority;
import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public List<RescueTeam> loadTeams(String path) throws FileOperationException, InvalidCsvDataException,
            InvalidTeamException {
        List<RescueTeam> teams = new ArrayList<>();
        List<String> lines = readLines(path);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("teamId")) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length != 8) {
                throw new InvalidCsvDataException("Team row " + (i + 1) + " does not have 8 values");
            }
            try {
                RescueTeam team = new RescueTeam(parts[0].trim(), Integer.parseInt(parts[1].trim()));
                team.setStatus(TeamStatus.valueOf(parts[2].trim().toUpperCase()));
                team.setCurrentIncidents(Integer.parseInt(parts[3].trim()));
                addParts(parts[4], value -> team.addMember(value));
                addParts(parts[5], value -> team.addAnimalType(AnimalType.valueOf(value.toUpperCase())));
                addParts(parts[6], value -> team.addSkill(value));
                addParts(parts[7], value -> team.addEquipment(new Equipment(value)));
                teams.add(team);
            } catch (IllegalArgumentException e) {
                throw new InvalidCsvDataException("Team row " + (i + 1) + " has invalid data");
            }
        }
        return teams;
    }

    public List<RescueIncident> loadIncidents(String path) throws FileOperationException, InvalidCsvDataException,
            InvalidAnimalTypeException, MissingLocationException, InvalidPriorityException {
        List<RescueIncident> incidents = new ArrayList<>();
        List<String> lines = readLines(path);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("incidentId")) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length != 13) {
                throw new InvalidCsvDataException("Incident row " + (i + 1) + " does not have 13 values");
            }
            AnimalType type;
            Condition condition;
            try {
                type = AnimalType.valueOf(parts[1].trim().toUpperCase());
                condition = Condition.valueOf(parts[2].trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new InvalidCsvDataException("Incident row " + (i + 1) + " has an invalid animal or condition");
            }
            int count;
            int risk;
            try {
                count = Integer.parseInt(parts[3].trim());
                risk = Integer.parseInt(parts[8].trim());
            } catch (NumberFormatException e) {
                throw new InvalidCsvDataException("Incident row " + (i + 1) + " has an invalid number");
            }
            Animal animal = AnimalFactory.create(type, condition, count);
            boolean danger = parts[5].trim().equalsIgnoreCase("true");
            RescueIncident incident = new RescueIncident(
                    parts[0].trim(), animal, parts[4].trim(), danger,
                    emptyToNull(parts[6]), emptyToNull(parts[7]), risk);
            try {
                if (!parts[10].trim().isEmpty()) {
                    incident.setPriority(Priority.valueOf(parts[10].trim().toUpperCase()));
                }
                if (!parts[11].trim().isEmpty()) {
                    incident.setScore(Integer.parseInt(parts[11].trim()));
                }
                incident.setAssignedTeamId(parts[12]);
                incident.setStatus(IncidentStatus.valueOf(parts[9].trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new InvalidCsvDataException("Incident row " + (i + 1) + " has an invalid status or priority");
            }
            incidents.add(incident);
        }
        return incidents;
    }

    public void saveTeams(String path, List<RescueTeam> teams) throws FileOperationException {
        List<String> lines = new ArrayList<>();
        lines.add("teamId,maxIncidents,status,currentIncidents,members,animalTypes,skills,equipment");
        for (RescueTeam team : teams) {
            lines.add(team.getTeamId() + ","
                    + team.getMaxIncidents() + ","
                    + team.getStatus() + ","
                    + team.getCurrentIncidents() + ","
                    + join(team.getMembers()) + ","
                    + joinEnums(team.getAnimalTypes()) + ","
                    + join(team.getSkills()) + ","
                    + joinEquipment(team.getEquipment()));
        }
        writeLines(path, lines);
    }

    public void saveIncidents(String path, List<RescueIncident> incidents) throws FileOperationException {
        List<String> lines = new ArrayList<>();
        lines.add("incidentId,animalType,condition,count,location,immediateDanger,specialRequirement,"
                + "reporterContact,environmentalRisk,status,priority,score,assignedTeamId");
        for (RescueIncident incident : incidents) {
            Animal animal = incident.getAnimal();
            lines.add(incident.getIncidentId() + ","
                    + animal.getType() + ","
                    + animal.getCondition() + ","
                    + animal.getCount() + ","
                    + incident.getLocation() + ","
                    + incident.isImmediateDanger() + ","
                    + blank(incident.getSpecialRequirement()) + ","
                    + blank(incident.getReporterContact()) + ","
                    + incident.getEnvironmentalRisk() + ","
                    + incident.getStatus() + ","
                    + blank(incident.getPriority()) + ","
                    + incident.getScore() + ","
                    + blank(incident.getAssignedTeamId()));
        }
        writeLines(path, lines);
    }

    public void writeReport(String path, List<RescueIncident> incidents) throws FileOperationException {
        List<String> lines = new ArrayList<>();
        lines.add("Completed rescues");
        for (RescueIncident incident : incidents) {
            if (incident.getStatus() == IncidentStatus.COMPLETED) {
                lines.add(incident.describe());
            }
        }
        lines.add("Pending rescues");
        for (RescueIncident incident : incidents) {
            if (incident.getStatus() != IncidentStatus.COMPLETED) {
                lines.add(incident.describe());
            }
        }
        writeLines(path, lines);
    }

    private List<String> readLines(String path) throws FileOperationException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new FileOperationException("Could not read " + path);
        }
        return lines;
    }

    private void writeLines(String path, List<String> lines) throws FileOperationException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new FileOperationException("Could not write " + path);
        }
    }

    private void addParts(String text, PartConsumer consumer) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        String[] parts = text.split("\\|");
        for (String part : parts) {
            if (!part.trim().isEmpty()) {
                consumer.accept(part.trim());
            }
        }
    }

    private String join(List<String> values) {
        return String.join("|", values);
    }

    private String joinEnums(List<AnimalType> values) {
        List<String> names = new ArrayList<>();
        for (AnimalType value : values) {
            names.add(value.name());
        }
        return String.join("|", names);
    }

    private String joinEquipment(List<Equipment> values) {
        List<String> names = new ArrayList<>();
        for (Equipment value : values) {
            names.add(value.getName());
        }
        return String.join("|", names);
    }

    private String blank(Object value) {
        return value == null ? "" : value.toString();
    }

    private String emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private interface PartConsumer {
        void accept(String value);
    }
}
