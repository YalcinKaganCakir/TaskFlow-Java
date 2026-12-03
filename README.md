# TaskFlow — Java Task Manager

A portfolio learning project: a Java 17+ command-line task manager demonstrating object-oriented programming, persistent storage, input validation and automated tests. No third-party libraries required.

## Features
- Add tasks with LOW, MEDIUM or HIGH priority
- List tasks by status, complete tasks and delete tasks
- View task statistics
- Save tasks between program runs to a local TSV data file
- Run standalone automated tests

## Technologies
Java 17+, Java NIO, records, enums, collections, streams; optional Bash scripts.

## Run (Windows PowerShell)
```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -d build src/taskflow/*.java
java -cp build taskflow.Main add HIGH Finish database assignment
java -cp build taskflow.Main list
java -cp build taskflow.Main stats
```

## Run (macOS / Linux)
```bash
bash scripts/run.sh add HIGH Finish database assignment
bash scripts/run.sh list
bash scripts/run.sh stats
```

## Tests
```bash
bash scripts/test.sh
```

Or compile src/taskflow/*.java and tests/taskflow/*.java into build/ and run taskflow.TaskServiceTest.

## Project structure
- src/taskflow: application code
- tests/taskflow: standalone regression tests
- scripts: run and test helpers

## Design
- Separates CLI, business logic, and file storage
- Uses immutable task objects and incrementing IDs
- Stores task titles with Base64-safe encoding
- Uses temporary files for safer saving
- This is a single-user learning project, not a production app

## Possible next steps
- Add a Spring Boot REST API
- Replace local storage with a database
- Add a graphical interface
- Add continuous integration

## License
MIT (see LICENSE).
