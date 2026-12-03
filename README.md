# Urban Wildlife Rescue Coordination System

A Java console program that helps a wildlife rescue group deal with animals found injured, trapped, displaced or abandoned in a city.

People report a rescue. The program stores the animal type, condition, place, how many animals there are, whether there is immediate danger, and any special kit needed. It then scores how urgent that report is as Critical, High, Medium or Low, and finds a free rescue team that can handle that animal, has the right skills and equipment, and still has space for another job. A coordinator can assign the team, and the team can mark the rescue as in progress or completed. All of this is saved in CSV files so the records stay after the program closes.

## Requirements
JDK 11 or newer (`java -version` and `javac -version` must both work).

## Run
- Windows: double-click `run.bat`, or open `src/ui/Main.java` in IntelliJ and click Run.
- macOS / Linux: `./run.sh`

## Run the tests
- Windows: `run-tests.bat`
- macOS / Linux: `./run-tests.sh`
- Or run `src/tests/AppTests.java` in IntelliJ.

## Project layout
- `src/model` entities: animals, incidents, teams, enums
- `src/exception` custom exceptions
- `src/service` priority calculation, team matching, incident manager, coordinator
- `src/io` CSV file handling
- `src/ui` console menus
- `src/tests` test runner
- `data` CSV files (teams, incidents, exported report)

## Using the program
Choose a role at the start: Reporter, Rescue Coordinator or Rescue Team.
Sample teams are T01 to T04. Sample incidents are INC-1001 to INC-1005.
The concurrency demo is Coordinator menu option 9. It uses separate demo files and does not change the real CSV data.
