import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaskManager
{
    private static final String DATA_DIR = "data";
    private static final String DATA_FILE = DATA_DIR + "/tasks.txt";
    private static final String EXPORT_FILE = DATA_DIR + "/tasks.csv";
    private static final int UPCOMING_DAYS = 7;

    // shared by list, upcoming, overdue and export so every view orders tasks the same way
    private static final Comparator<Task> BY_DUE_DATE_THEN_PRIORITY =
            Comparator.comparing(Task::getDueDate).thenComparing(Task::getPriority);

    private final List<Task> tasks = new ArrayList<>();

    public TaskManager()
    {
        loadTasks();
    }

    public boolean hasTasks()
    {
        return !tasks.isEmpty();
    }

    public void addTask(String title, LocalDate dueDate, int priority)
    {
        tasks.add(new Task(title, dueDate, priority));
        saveTasks();
    }

    public void listTasks()
    {
        if (tasks.isEmpty())
        {
            System.out.println("No tasks found.");
            return;
        }

        // sorted in place (not a copy) so the numbers printed here match the
        // indexes markComplete() uses.
        tasks.sort(BY_DUE_DATE_THEN_PRIORITY);

        System.out.println("\n--- All Tasks ---");
        for (int i = 0; i < tasks.size(); i++)
        {
            System.out.printf("%d. %s%n", i + 1, tasks.get(i));
        }
    }

    public void markComplete(int number)
    {
        if (number < 1 || number > tasks.size())
        {
            System.out.println("Invalid task number.");
            return;
        }

        Task task = tasks.get(number - 1);
        task.setCompleted(true);
        saveTasks();
        System.out.println("Marked \"" + task.getTitle() + "\" as complete.");
    }

    public void showUpcoming()
    {
        LocalDate today = LocalDate.now();
        LocalDate cutoff = today.plusDays(UPCOMING_DAYS);

        List<Task> upcoming = new ArrayList<>();
        for (Task t : tasks)
        {
            boolean dueInWindow = !t.getDueDate().isBefore(today) && !t.getDueDate().isAfter(cutoff);
            if (!t.isCompleted() && dueInWindow)
            {
                upcoming.add(t);
            }
        }

        if (upcoming.isEmpty())
        {
            System.out.println("No upcoming tasks in the next " + UPCOMING_DAYS + " days.");
            return;
        }

        upcoming.sort(BY_DUE_DATE_THEN_PRIORITY);

        System.out.println("\n--- Upcoming (next " + UPCOMING_DAYS + " days) ---");
        for (Task t : upcoming)
        {
            System.out.println(t);
        }
    }

    public void showOverdue()
    {
        LocalDate today = LocalDate.now();

        List<Task> overdue = new ArrayList<>();
        for (Task t : tasks)
        {
            if (!t.isCompleted() && t.getDueDate().isBefore(today))
            {
                overdue.add(t);
            }
        }

        if (overdue.isEmpty())
        {
            System.out.println("No overdue tasks.");
            return;
        }

        overdue.sort(BY_DUE_DATE_THEN_PRIORITY);

        System.out.println("\n--- Overdue ---");
        for (Task t : overdue)
        {
            System.out.println(t);
        }
    }

    public void exportToCsv()
    {
        if (tasks.isEmpty())
        {
            System.out.println("No tasks to export.");
            return;
        }

        new File(DATA_DIR).mkdirs();

        // sorted copy so the spreadsheet is ordered by urgency without
        // reordering the live list (which would change task numbers).
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(BY_DUE_DATE_THEN_PRIORITY);

        try (PrintWriter writer = new PrintWriter(new FileWriter(EXPORT_FILE)))
        {
            writer.println("title,due_date,priority,completed");
            for (Task t : sorted)
            {
                writer.println(escapeCsv(t.getTitle()) + "," + t.getDueDate() + ","
                        + t.getPriorityLabel() + "," + t.isCompleted());
            }
            System.out.println("Exported " + sorted.size() + " task(s) to " + EXPORT_FILE);
        }
        catch (IOException e)
        {
            System.out.println("Error exporting tasks: " + e.getMessage());
        }
    }

    // a title like: Read ch 1, 2 would otherwise be split into two columns
    // by spreadsheet apps. Fields with commas or quotes get wrapped in quotes,
    // and quotes inside are doubled, which is the standard CSV rule.
    private static String escapeCsv(String value)
    {
        if (value.contains(",") || value.contains("\""))
        {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private void saveTasks()
    {
        // the data folder doesn't exist on a fresh clone so create it first.
        new File(DATA_DIR).mkdirs();

        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE)))
        {
            for (Task t : tasks)
            {
                writer.println(t.toFileString());
            }
        }
        catch (IOException e)
        {
            System.out.println("Error saving tasks: " + e.getMessage());
        }
    }

    private void loadTasks()
    {
        File file = new File(DATA_FILE);
        if (!file.exists())
        {
            return;
        }

        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                if (line.isBlank())
                {
                    continue;
                }

                // "|" is a regex special character, so it must be escaped.
                String[] parts = line.split("\\|");
                if (parts.length != 4)
                {
                    skipped++;
                    continue;
                }

                try
                {
                    tasks.add(new Task(parts[0], LocalDate.parse(parts[1]),
                            Boolean.parseBoolean(parts[2]), Integer.parseInt(parts[3])));
                }
                catch (DateTimeParseException | NumberFormatException e)
                {
                    skipped++;
                }
            }
        }
        catch (IOException e)
        {
            System.out.println("Error loading tasks: " + e.getMessage());
        }

        // surface bad lines instead of dropping them silently so a hand-edited
        // or corrupted file doesn't make tasks vanish without explanation.
        if (skipped > 0)
        {
            System.out.println("Warning: skipped " + skipped + " unreadable line(s) in " + DATA_FILE);
        }
    }
}