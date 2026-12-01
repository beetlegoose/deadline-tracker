# Deadline Tracker

A simple command-line Java tool for tracking assignment and personal due dates.

## The Problem
I constantly lose track of assignment due dates, exam dates, and personal deadlines across different classes and platforms. Checking multiple places and trying to prioritize what needs attention first is time-consuming and stressful. This tool keeps everything in one local place and helps me quickly see what is most urgent.

## How It Works
The program runs in the terminal. You can add tasks with a due date and priority, list all tasks sorted by urgency, mark tasks as complete, view only the tasks due in the next 7 days, see which incomplete tasks are already overdue, and export everything to a CSV file for spreadsheets. All data is saved to a local text file so it persists between runs.

Three classes divide the work:
- `Main` reads commands from the user and validates input.
- `TaskManager` holds the task list, sorts and filters it, and loads/saves the data file.
- `Task` represents a single task (title, due date, priority, completed status).

![System Diagram](docs/system-diagram.png)

## Tech Stack
- **Language:** Java 17+
- **Libraries:** None (uses only the standard library)
- **Date handling:** `java.time.LocalDate`
- **Data storage:** Local text file (`data/tasks.txt`), one task per line in the format `title|dueDate|completed|priority`

## Setup & Run

You need Java 17 or newer (JDK, not just the runtime) and Git.

1. Clone the repository:
   ```bash
   git clone https://github.com/beetlegoose/deadline-tracker.git
   cd deadline-tracker
   ```
2. Compile (run this from the project root, not from inside `src`):
   ```bash
   javac -d out src/*.java
   ```
3. Run:
   ```bash
   java -cp out Main
   ```

Run the program from the project root so it finds the `data/` folder. The folder and `tasks.txt` are created automatically the first time you add a task.

### Commands

| Command | What it does |
|---|---|
| `add` | Prompts for a title, due date (`YYYY-MM-DD`), and priority (1=High, 2=Medium, 3=Low; default 2) |
| `list` | Shows all tasks sorted by due date, then priority |
| `complete` | Shows the list and marks the task number you enter as complete |
| `upcoming` | Shows incomplete tasks due within the next 7 days |
| `overdue` | Shows incomplete tasks whose due date has passed |
| `export` | Writes all tasks to `data/tasks.csv` for use in a spreadsheet |
| `quit` | Exits the program |

### Example session

```
=== Deadline Tracker ===
Commands: add | list | complete | upcoming | overdue | export | quit

> add
Task title: Finish homework
Due date (YYYY-MM-DD): 2026-12-05
Priority (1=High, 2=Medium, 3=Low) [2]: 1
Task added.

> add
Task title: Study for exam
Due date (YYYY-MM-DD): 2026-12-03
Priority (1=High, 2=Medium, 3=Low) [2]:
Task added.

> list

--- All Tasks ---
1. [ ] 2026-12-03   Medium     Study for exam
2. [ ] 2026-12-05   High       Finish homework

> complete
Enter task number to mark complete: 1
Marked "Study for exam" as complete.

> upcoming

--- Upcoming (next 7 days) ---
[ ] 2026-12-05   High       Finish homework

> quit
Goodbye!
```

### Input handling
- Empty titles, titles containing `|`, and malformed dates are rejected with a message.
- An invalid or blank priority falls back to Medium.
- Unreadable lines in `data/tasks.txt` are skipped with a warning instead of crashing.
- Ending input (Ctrl+D) exits cleanly.

## Roadmap
- [x] Task class with title, due date, priority, and completed status
- [x] Add and list tasks, sorted by due date then priority
- [x] Mark tasks complete
- [x] Save and load tasks from `data/tasks.txt`
- [x] `upcoming` view for the next 7 days
- [x] Input validation and error handling
- [x] Priority levels (planned as Schedule, pulled into the MVP)
- [x] **Schedule feature:** Export to CSV (`export` command)
- [x] `overdue` view (not in the original plan; added because `upcoming` hides past-due tasks)
- [ ] Recurring tasks
- [ ] Categories / tags
- [ ] Better terminal formatting