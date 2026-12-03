package tests;

import exception.InvalidAnimalTypeException;
import exception.InvalidCsvDataException;
import exception.InvalidPriorityException;
import exception.InvalidTeamException;
import exception.MissingLocationException;
import model.Animal;
import model.AnimalFactory;
import model.AnimalType;
import model.Bird;
import model.Condition;
import model.Equipment;
import model.Priority;
import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;
import service.PriorityCalculator;
import service.TeamMatcher;
import io.FileManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class AppTests {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        checkScore();
        checkBands();
        checkMissingLocation();
        checkBadRisk();
        checkMissingAnimalType();
        checkTeamMatch();
        checkBusyTeam();
        checkDuplicateTeam();
        checkCsvLoad();
        checkBadCsv();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
    }

    private static void checkScore() {
        try {
            Animal bird = new Bird(Condition.INJURED, 1);
            RescueIncident incident = new RescueIncident(
                    "INC-1", bird, "Colombo", true, null, "0700", 2);
            int score = new PriorityCalculator().calculateScore(incident);
            check("injured bird in danger scores 75", score == 75);
        } catch (Exception e) {
            check("injured bird in danger scores 75", false);
        }
    }

    private static void checkBands() {
        PriorityCalculator calculator = new PriorityCalculator();
        check("60 is Critical", calculator.categorise(60) == Priority.CRITICAL);
        check("40 is High", calculator.categorise(40) == Priority.HIGH);
        check("25 is Medium", calculator.categorise(25) == Priority.MEDIUM);
        check("24 is Low", calculator.categorise(24) == Priority.LOW);
    }

    private static void checkMissingLocation() {
        boolean thrown = false;
        try {
            new RescueIncident("INC-2", new Bird(Condition.INJURED, 1), "  ", false, null, "0700", 1);
        } catch (MissingLocationException e) {
            thrown = true;
        } catch (Exception e) {
            thrown = false;
        }
        check("blank location is rejected", thrown);
    }

    private static void checkBadRisk() {
        boolean thrown = false;
        try {
            new RescueIncident("INC-3", new Bird(Condition.INJURED, 1), "Colombo", false, null, "0700", 9);
        } catch (InvalidPriorityException e) {
            thrown = true;
        } catch (Exception e) {
            thrown = false;
        }
        check("risk outside 1 to 3 is rejected", thrown);
    }

    private static void checkMissingAnimalType() {
        boolean thrown = false;
        try {
            AnimalFactory.create(null, Condition.INJURED, 1);
        } catch (InvalidAnimalTypeException e) {
            thrown = true;
        }
        check("missing animal type is rejected", thrown);
    }

    private static void checkTeamMatch() {
        try {
            RescueIncident incident = new RescueIncident(
                    "INC-4", new Bird(Condition.INJURED, 1), "Colombo", true, "carrier", "0700", 2);
            RescueTeam team = birdTeam("T01");
            boolean eligible = new TeamMatcher().isEligible(incident, team);
            check("bird team with first aid and a carrier is eligible", eligible);
        } catch (Exception e) {
            check("bird team with first aid and a carrier is eligible", false);
        }
    }

    private static void checkBusyTeam() {
        try {
            RescueIncident incident = new RescueIncident(
                    "INC-5", new Bird(Condition.INJURED, 1), "Colombo", true, "carrier", "0700", 2);
            RescueTeam team = birdTeam("T02");
            team.setStatus(TeamStatus.UNAVAILABLE);
            boolean eligible = new TeamMatcher().isEligible(incident, team);
            check("unavailable team is not eligible", !eligible);
        } catch (Exception e) {
            check("unavailable team is not eligible", false);
        }
    }

    private static void checkDuplicateTeam() {
        boolean thrown = false;
        try {
            new RescueTeam("  ", 1);
        } catch (InvalidTeamException e) {
            thrown = true;
        }
        check("blank team id is rejected", thrown);
    }

    private static void checkCsvLoad() {
        try {
            Path dir = Files.createTempDirectory("uwr-tests");
            Path teams = dir.resolve("teams.csv");
            Path incidents = dir.resolve("incidents.csv");
            Files.writeString(teams, String.join("\n",
                    "teamId,maxIncidents,status,currentIncidents,members,animalTypes,skills,equipment",
                    "T01,2,AVAILABLE,0,Ann,BIRD,first aid,carrier"));
            Files.writeString(incidents, String.join("\n",
                    "incidentId,animalType,condition,count,location,immediateDanger,specialRequirement,reporterContact,environmentalRisk,status,priority,score,assignedTeamId",
                    "INC-1001,BIRD,INJURED,1,Colombo,true,carrier,0700,2,REPORTED,CRITICAL,75,"));
            FileManager files = new FileManager();
            List<RescueTeam> loadedTeams = files.loadTeams(teams.toString());
            List<RescueIncident> loadedIncidents = files.loadIncidents(incidents.toString());
            check("csv loads one team and one incident",
                    loadedTeams.size() == 1 && loadedIncidents.size() == 1);
        } catch (Exception e) {
            check("csv loads one team and one incident", false);
        }
    }

    private static void checkBadCsv() {
        boolean thrown = false;
        try {
            Path dir = Files.createTempDirectory("uwr-bad");
            Path teams = dir.resolve("teams.csv");
            Files.writeString(teams, "teamId,maxIncidents\nT01");
            new FileManager().loadTeams(teams.toString());
        } catch (InvalidCsvDataException e) {
            thrown = true;
        } catch (Exception e) {
            thrown = false;
        }
        check("a short csv row is rejected", thrown);
    }

    private static RescueTeam birdTeam(String id) throws InvalidTeamException {
        RescueTeam team = new RescueTeam(id, 2);
        team.addAnimalType(AnimalType.BIRD);
        team.addSkill("first aid");
        team.addEquipment(new Equipment("carrier"));
        return team;
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }
}
