import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaskManager 
{
    private List<Task> tasks;
    private final String dataFile = "data/tasks.txt";

    public TaskManager() 
    {
        tasks = new ArrayList<>();
        loadTasks();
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

        // Sort by due date then sorte by priority
        tasks.sort(Comparator.comparing(Task::getDueDate)
                             .thenComparing(Task::getPriority));

        System.out.println("\n--- All Tasks ---");
        for (int i = 0; i < tasks.size(); i++) 
        {
            System.out.printf("%d. %s%n", i + 1, tasks.get(i));
        }
    }

    public void markComplete(int index) 
    {
        if (index < 1 || index > tasks.size()) 
        {
            System.out.println("Invalid task number.");
            return;
        }
        Task task = tasks.get(index - 1);
        task.setCompleted(true);
        saveTasks();
        System.out.println("Marked \"" + task.getTitle() + "\" as complete.");
    }

    public void showUpcoming() 
    {
        LocalDate today = LocalDate.now();
        LocalDate weekLater = today.plusDays(7);

        List<Task> upcoming = new ArrayList<>();
        for (Task t : tasks) 
        {
            if (!t.isCompleted() && !t.getDueDate().isBefore(today) && !t.getDueDate().isAfter(weekLater)) 
            {
                upcoming.add(t);
            }
        }

        if (upcoming.isEmpty()) 
        {
            System.out.println("No upcoming tasks in the next 7 days.");
            return;
        }

        upcoming.sort(Comparator.comparing(Task::getDueDate)
                                .thenComparing(Task::getPriority));

        System.out.println("\n--- Upcoming (next 7 days) ---");
        for (Task t : upcoming) 
        {
            System.out.println(t);
        }
    }

    private void saveTasks() 
    {
        try 
        {
            //  checkk for the data folder exists
            new File("data").mkdirs();

            try (PrintWriter writer = new PrintWriter(new FileWriter(dataFile))) 
            {
                for (Task t : tasks) 
                {
                    writer.println(t.toFileString());
                }
            }
        } catch (IOException e) 
        {
            System.out.println("Error saving tasks: " + e.getMessage());
        }
    }

    private void loadTasks() 
    {
        File file = new File(dataFile);
        if (!file.exists()) 
        {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) 
        {
            String line;
            while ((line = reader.readLine()) != null) 
            {
                String[] parts = line.split("\\|");
                if (parts.length == 4) 
                {
                    try 
                    {
                        String title = parts[0];
                        LocalDate due = LocalDate.parse(parts[1]);
                        boolean completed = Boolean.parseBoolean(parts[2]);
                        int priority = Integer.parseInt(parts[3]);
                        tasks.add(new Task(title, due, completed, priority));
                    } catch (DateTimeParseException | NumberFormatException e) 
                    {
                    }
                }
            }
        } catch (IOException e) 
        {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
    }
}
