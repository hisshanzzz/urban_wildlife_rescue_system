package ui;

import exception.RescueException;
import model.Animal;
import model.AnimalFactory;
import model.AnimalType;
import model.Condition;
import model.IncidentStatus;
import model.RescueIncident;
import model.RescueTeam;
import service.RescueCoordinator;

import java.util.List;
import java.util.Scanner;

public class Main {
    private final RescueCoordinator coordinator;
    private final Scanner input;

    public Main() {
        this.coordinator = new RescueCoordinator();
        this.input = new Scanner(System.in);
    }

    public static void main(String[] args) {
        Main app = new Main();
        try {
            app.coordinator.load();
            app.run();
        } catch (Exception e) {
            System.out.println("Could not start: " + e.getMessage());
        }
    }

    private void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("Urban Wildlife Rescue");
            System.out.println("1. Reporter");
            System.out.println("2. Rescue Coordinator");
            System.out.println("3. Rescue Team");
            System.out.println("0. Exit");
            switch (readChoice()) {
                case 1:
                    reporterMenu();
                    break;
                case 2:
                    coordinatorMenu();
                    break;
                case 3:
                    teamMenu();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Choose a number from the menu.");
            }
        }
    }

    private void reporterMenu() {
        boolean open = true;
        while (open) {
            System.out.println();
            System.out.println("Reporter");
            System.out.println("1. Report an incident");
            System.out.println("2. View an incident");
            System.out.println("0. Back");
            switch (readChoice()) {
                case 1:
                    reportIncident();
                    break;
                case 2:
                    viewIncident(false);
                    break;
                case 0:
                    open = false;
                    break;
                default:
                    System.out.println("Choose a number from the menu.");
            }
        }
    }

    private void coordinatorMenu() {
        boolean open = true;
        while (open) {
            System.out.println();
            System.out.println("Rescue Coordinator");
            System.out.println("1. View incidents");
            System.out.println("2. View one incident");
            System.out.println("3. Assess priority");
            System.out.println("4. Register a team");
            System.out.println("5. Search teams");
            System.out.println("6. Assign a team");
            System.out.println("7. Update incident status");
            System.out.println("8. Save a rescue report");
            System.out.println("9. Run the concurrency demo");
            System.out.println("0. Back");
            switch (readChoice()) {
                case 1:
                    listIncidents(true);
                    break;
                case 2:
                    viewIncident(true);
                    break;
                case 3:
                    assess();
                    break;
                case 4:
                    registerTeam();
                    break;
                case 5:
                    searchTeams();
                    break;
                case 6:
                    assignTeam();
                    break;
                case 7:
                    updateStatus();
                    break;
                case 8:
                    writeReport();
                    break;
                case 9:
                    concurrencyDemo();
                    break;
                case 0:
                    open = false;
                    break;
                default:
                    System.out.println("Choose a number from the menu.");
            }
        }
    }

    private void teamMenu() {
        boolean open = true;
        while (open) {
            System.out.println();
            System.out.println("Rescue Team");
            System.out.println("1. View assigned incidents");
            System.out.println("2. Update incident status");
            System.out.println("0. Back");
            switch (readChoice()) {
                case 1:
                    listIncidents(true);
                    break;
                case 2:
                    updateStatus();
                    break;
                case 0:
                    open = false;
                    break;
                default:
                    System.out.println("Choose a number from the menu.");
            }
        }
    }

    private void reportIncident() {
        try {
            AnimalType type = readAnimalType();
            Condition condition = readCondition();
            int count = readInt("Number of animals: ");
            String location = readLine("Location: ");
            boolean danger = readYesNo("Immediate danger");
            int risk = readInt("Environmental risk (1 to 3): ");
            String requirement = readLine("Special requirement (leave blank if none): ");
            String contact = readLine("Reporter contact: ");
            if (requirement.isEmpty()) {
                requirement = null;
            }
            Animal animal = AnimalFactory.create(type, condition, count);
            RescueIncident incident = coordinator.reportIncident(
                    animal, location, danger, requirement, contact, risk);
            coordinator.save();
            System.out.println("Saved " + incident.getIncidentId()
                    + " score " + incident.getScore()
                    + " " + incident.getPriority()
                    + " " + incident.getStatus());
        } catch (RescueException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void viewIncident(boolean showContact) {
        try {
            RescueIncident incident = coordinator.viewIncident(readLine("Incident id: "));
            printIncident(incident, showContact);
        } catch (RescueException e) {
            System.out.println(e.getMessage());
        }
    }

    private void listIncidents(boolean showContact) {
        List<RescueIncident> incidents = coordinator.getIncidents();
        if (incidents.isEmpty()) {
            System.out.println("No incidents.");
            return;
        }
        for (RescueIncident incident : incidents) {
            printIncident(incident, showContact);
            System.out.println("---");
        }
    }

    private void printIncident(RescueIncident incident, boolean showContact) {
        System.out.println(incident.getIncidentId()
                + " " + incident.getAnimal().describe()
                + " at " + incident.getLocation());
        System.out.println("Danger: " + incident.isImmediateDanger()
                + "  Risk: " + incident.getEnvironmentalRisk()
                + "  Score: " + incident.getScore()
                + "  Priority: " + incident.getPriority()
                + "  Status: " + incident.getStatus());
        System.out.println("Team: " + incident.getAssignedTeamId());
        if (showContact) {
            System.out.println("Contact: " + incident.getReporterContact());
            System.out.println("Requirement: " + incident.getSpecialRequirement());
        }
    }

    private void assess() {
        try {
            String id = readLine("Incident id: ");
            System.out.println(id + " is " + coordinator.assessPriority(id));
            coordinator.save();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void registerTeam() {
        try {
            String teamId = readLine("Team id: ");
            int max = readInt("Maximum incidents at once: ");
            coordinator.registerTeam(teamId, max);
            coordinator.addTeamMember(teamId, readLine("Member name: "));
            coordinator.addTeamAnimal(teamId, readAnimalType());
            coordinator.addTeamSkill(teamId, readLine("Skill: "));
            String equipment = readLine("Equipment (leave blank if none): ");
            if (!equipment.isEmpty()) {
                coordinator.addTeamEquipment(teamId, equipment);
            }
            coordinator.save();
            System.out.println("Registered " + teamId);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void searchTeams() {
        try {
            List<RescueTeam> teams = coordinator.searchTeams(readLine("Incident id: "));
            if (teams.isEmpty()) {
                System.out.println("No suitable team is free.");
                return;
            }
            for (RescueTeam team : teams) {
                System.out.println(team.describe());
            }
        } catch (RescueException e) {
            System.out.println(e.getMessage());
        }
    }

    private void assignTeam() {
        try {
            String incidentId = readLine("Incident id: ");
            String teamId = readLine("Team id: ");
            if (!readYesNo("Confirm this assignment")) {
                System.out.println("Assignment cancelled.");
                return;
            }
            coordinator.assignTeam(incidentId, teamId);
            coordinator.save();
            System.out.println(incidentId + " assigned to " + teamId);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void updateStatus() {
        try {
            String id = readLine("Incident id: ");
            System.out.println("1. In progress");
            System.out.println("2. Completed");
            IncidentStatus status = readChoice() == 2
                    ? IncidentStatus.COMPLETED
                    : IncidentStatus.IN_PROGRESS;
            coordinator.updateStatus(id, status);
            coordinator.save();
            System.out.println(id + " is now " + status);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void writeReport() {
        try {
            coordinator.writeReport("data/rescue_report.txt");
            System.out.println("Wrote data/rescue_report.txt");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void concurrencyDemo() {
        try {
            for (String line : coordinator.runConcurrencyDemo()) {
                System.out.println(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private AnimalType readAnimalType() {
        System.out.println("Animal type: 1 Bird  2 Reptile  3 Mammal");
        switch (readChoice()) {
            case 2:
                return AnimalType.REPTILE;
            case 3:
                return AnimalType.MAMMAL;
            default:
                return AnimalType.BIRD;
        }
    }

    private Condition readCondition() {
        System.out.println("Condition: 1 Injured  2 Trapped  3 Displaced  4 Abandoned");
        switch (readChoice()) {
            case 2:
                return Condition.TRAPPED;
            case 3:
                return Condition.DISPLACED;
            case 4:
                return Condition.ABANDONED;
            default:
                return Condition.INJURED;
        }
    }

    private int readChoice() {
        return readInt("> ");
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        while (!input.hasNextInt()) {
            input.nextLine();
            System.out.print(prompt);
        }
        int value = input.nextInt();
        input.nextLine();
        return value;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private boolean readYesNo(String prompt) {
        System.out.print(prompt + " (yes/no): ");
        String answer = input.nextLine().trim();
        return answer.equalsIgnoreCase("yes") || answer.equalsIgnoreCase("y");
    }
}
