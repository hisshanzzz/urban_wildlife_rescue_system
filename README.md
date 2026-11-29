# Urban Wildlife Rescue Coordination System

Java console application for CM2601 (Robert Gordon University).

## Requirements
JDK 11 or newer (`java -version` and `javac -version` must both work).

## Run
- Windows: double-click `run.bat` or run it in Command Prompt.
- macOS / Linux: `./run.sh`

## Run the tests
- Windows: `run-tests.bat`
- macOS / Linux: `./run-tests.sh`

## Project layout
- `src/model` entities: animals, incidents, teams, enums
- `src/exception` custom exceptions
- `src/service` priority calculation, team matching, incident manager, coordinator
- `src/io` CSV file handling
- `src/ui` console menus
- `src/util` logger
- `src/tests` test runner
- `data` CSV files (teams, incidents, exported report)
- `logs/app.log` is created when the program runs

## Using the program
Choose a role at the start: Reporter, Rescue Coordinator or Rescue Team.
Sample teams are T01 to T04. Sample incidents are INC-1001 to INC-1005.
The concurrency demo (Coordinator menu, option 13) uses separate demo files and does not change real data.
