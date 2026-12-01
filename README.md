# Deadline Tracker

A simple command-line Java tool for tracking assignment and personal due dates.

## The Problem
I constantly lose track of assignment due dates, exam dates, and personal deadlines across different classes and platforms. Checking multiple places and trying to prioritize what needs attention first is time-consuming and stressful. This tool keeps everything in one local place and helps me quickly see what is most urgent.

## How It Works
The program runs in the terminal. You can add tasks with a due date and priority, list all tasks sorted by urgency, mark tasks as complete, and view only the tasks due in the next 7 days. All data is saved to a local text file so it persists between runs.

![System Diagram](docs/Screenshot%202026-11-01%20213814.png)

## Tech Stack
- **Language:** Java 17+
- **Libraries:** None (uses only the standard library)
- **Date handling:** `java.time.LocalDate`
- **Data storage:** Local text file (`data/tasks.txt`)

## Setup & Run

1. Clone the repository:
   ```bash
   git clone https://github.com/beetlegoose/deadline-tracker.git
   cd deadline-tracker
