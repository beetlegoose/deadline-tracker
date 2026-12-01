import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main
{
    private static final int DEFAULT_PRIORITY = 2;

    public static void main(String[] args)
    {
        TaskManager manager = new TaskManager();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Deadline Tracker ===");
        System.out.println("Commands: add | list | complete | upcoming | overdue | export | quit");

        while (true)
        {
            String input = prompt(scanner, "\n> ");

            // prompt() returns null when input ends (Ctrl+D or piped input
            // running out); nextLine() would throw there, so exit cleanly.
            if (input == null || input.toLowerCase().equals("quit") || input.toLowerCase().equals("exit"))
            {
                System.out.println("Goodbye!");
                break;
            }

            // lowercased so "ADD" and "Add" work the same as "add".
            switch (input.toLowerCase())
            {
                case "add":
                    handleAdd(manager, scanner);
                    break;
                case "list":
                    manager.listTasks();
                    break;
                case "complete":
                    handleComplete(manager, scanner);
                    break;
                case "upcoming":
                    manager.showUpcoming();
                    break;
                case "overdue":
                    manager.showOverdue();
                    break;
                case "export":
                    manager.exportToCsv();
                    break;
                default:
                    System.out.println("Unknown command. Try: add | list | complete | upcoming | overdue | export | quit");
            }
        }

        scanner.close();
    }

    /**
     * prints a prompt and reads one trimmed line.
     * returns null if there is no more input, so callers can stop
     * instead of crashing with NoSuchElementException.
     */
    private static String prompt(Scanner scanner, String message)
    {
        System.out.print(message);
        if (!scanner.hasNextLine())
        {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static void handleAdd(TaskManager manager, Scanner scanner)
    {
        String title = prompt(scanner, "Task title: ");
        if (title == null || title.isEmpty())
        {
            System.out.println("Title cannot be empty.");
            return;
        }

        // "|" separates fields in the save file, so it can't appear in a title.
        if (title.contains("|"))
        {
            System.out.println("Title cannot contain the '|' character.");
            return;
        }

        String dateStr = prompt(scanner, "Due date (YYYY-MM-DD): ");
        if (dateStr == null)
        {
            return;
        }

        LocalDate dueDate;
        try
        {
            dueDate = LocalDate.parse(dateStr);
        }
        catch (DateTimeParseException e)
        {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        String prioStr = prompt(scanner, "Priority (1=High, 2=Medium, 3=Low) [2]: ");
        int priority = parsePriority(prioStr);

        manager.addTask(title, dueDate, priority);
        System.out.println("Task added.");
    }

    /**
     * falls back to the default for blank, non-numeric, or out-of-range input.
     * priority is optional, so bad input shouldn't block adding the task.
     */
    private static int parsePriority(String input)
    {
        if (input == null || input.isEmpty())
        {
            return DEFAULT_PRIORITY;
        }

        try
        {
            int priority = Integer.parseInt(input);
            return (priority >= 1 && priority <= 3) ? priority : DEFAULT_PRIORITY;
        }
        catch (NumberFormatException e)
        {
            return DEFAULT_PRIORITY;
        }
    }

    private static void handleComplete(TaskManager manager, Scanner scanner)
    {
        if (!manager.hasTasks())
        {
            System.out.println("No tasks found.");
            return;
        }
        manager.listTasks();

        String numStr = prompt(scanner, "Enter task number to mark complete: ");
        if (numStr == null)
        {
            return;
        }

        try
        {
            manager.markComplete(Integer.parseInt(numStr));
        }
        catch (NumberFormatException e)
        {
            System.out.println("Please enter a valid number.");
        }
    }
}