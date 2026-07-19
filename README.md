# To-Do List Manager with Local Storage

A Java application for managing personal or work tasks, with full CRUD
functionality and local file-based persistence — available in both a
**console edition** and a **Swing GUI edition**, sharing the same core logic.

## Overview
This project lets users add, view, update, delete, complete, search, filter,
and sort tasks — with all data automatically saved to a local CSV file so it
survives application restarts. Both editions run on the exact same
`TaskService` (business logic) and `FileTaskRepository` (storage layer); only
the presentation layer differs.

## Problem Statement
Manual task tracking (sticky notes, memory) leads to missed deadlines and no
visibility into workload. This project solves that with a structured,
persistent task management system built entirely in Java.

## Industry Relevance
The same CRUD + persistence + status-lifecycle pattern underlies real tools
like Jira, Asana, and Todoist. This project demonstrates the fundamentals
behind enterprise workflow and productivity systems, and shows how Java
still powers reliable backend and application logic even in an AI-driven
software landscape.

## Java Concepts Used
OOP (encapsulation, constructors), enums, Collections (ArrayList), file
handling, `LocalDate`, `Comparator`-based sorting, custom exceptions, input
validation, CRUD design, Swing GUI event handling.

## Features
- Add / View / Update / Delete tasks
- Mark tasks Completed / Pending
- Priority (Low–Critical), Category, and Due Date tracking
- Search by title, filter by status/priority/category
- Overdue detection
- Sort by due date or priority
- Task summary report
- Automatic local storage (CSV) — data persists across restarts
- Available in both **console** and **Swing GUI** editions, sharing the same core logic

## Task Lifecycle
Created (Pending) → In Progress → Completed
↘ Overdue (if due date passed & incomplete)
↘ Deleted

## Architecture
Main (console UI) ─┐
├─→ TaskService (business logic) → FileTaskRepository (CSV persistence)
TaskManagerGUI ─────┘                  ↓
Task model + enums
Both entry points call the same service and repository — swapping the UI
required zero changes to business logic or storage.

## Folder Structure
To-Do-List-Manager-Local-Storage/
├── src/
│   ├── model/          (Task, TaskPriority, TaskStatus, TaskCategory)
│   ├── service/        (TaskService)
│   ├── repository/     (FileTaskRepository)
│   ├── exception/       (TaskNotFoundException)
│   ├── main/
│   │   └── Main.java              ← console edition entry point
│   └── gui/
│       └── TaskManagerGUI.java    ← GUI edition entry point
├── data/tasks.csv       (shared local storage file)
├── outputs/
├── logs/
├── screenshots/
│   ├── console/
│   └── gui/
├── docs/
├── README.md
└── .gitignore

## Local Storage Approach
Tasks are stored as CSV rows in `data/tasks.csv`. Chosen over serialization/JSON
for readability and zero external dependencies. The repository auto-creates
the file if missing and skips corrupted lines instead of crashing. Both
editions read and write the same file, so they're fully interoperable.

## How to Run

### Console Edition
```bash
javac -d out src/model/*.java src/exception/*.java src/utility/*.java src/repository/*.java src/service/*.java src/main/*.java
java -cp out main.Main
```

### GUI Edition
```bash
javac -d out src/model/*.java src/exception/*.java src/repository/*.java src/service/*.java src/gui/*.java
java -cp out gui.TaskManagerGUI
```

## Sample Menu (Console)
--- MAIN MENU ---

Add Task
View All Tasks
Update Task
Delete Task
Mark Task Completed
Mark Task Pending
Search Task by Title
Filter Tasks
Sort by Due Date
Sort by Priority
Task Summary
Exit


## Sample Output
#1 | Finish DSA assignment  | HIGH  | STUDY | PENDING | Due: 2026-07-22

## GUI Features
- Add / update / delete tasks via form fields
- Table view of all tasks (JTable) with live refresh
- Mark completed/pending with one click
- Search by title, filter by status/overdue
- Sort by due date or priority
- Live task summary panel

## Screenshots
![outputs](outputs/1.png)
![outputs](outputs/2.png)
![outputs](outputs/3.png)
![outputs](outputs/4.png)
![outputs](outputs/5.png)
![outputs](outputs/6.png)

## Limitations
- CSV storage (not suited for large-scale/multi-user use)
- Single-user, no authentication
- GUI edition has no reminders/notifications yet

## Future Improvements
- SQLite or JSON storage
- Reminders and recurring tasks
- Multi-user login
- JavaFX version with dark mode
- Calendar integration

## Learning Outcomes
Practiced OOP design, layered architecture, file-based persistence, enum-driven
validation, Swing GUI development, and building a placement-ready, testable
Java application with two interchangeable front ends on one shared core.

## Author
Rakshitha A S — B.E. Cybersecurity Engineering
