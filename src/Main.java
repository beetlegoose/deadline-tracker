import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main 
{
    public static void main(String[] args) 
    {
        TaskManager manager = new TaskManager();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Deadline Tracker ===");
        System.out.println("Commands: add | list | complete | upcoming | quit");

        while (true) 
        {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("quit") || input.equals("exit")) 
            {
                System.out.println("Goodbye!");
                break;
            }

            switch (input) 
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
                default:
                    System.out.println("Unknown command. Try: add | list | complete | upcoming | quit");
            }
        }

        scanner.close();
    }

    private static void handleAdd(TaskManager manager, Scanner scanner) 
    {
        System.out.print("Task title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) 
        {
            System.out.println("Title cannot be empty.");
            return;
        }

        System.out.print("Due date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate dueDate;
        try 
        {
            dueDate = LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) 
        {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        System.out.print("Priority (1=High, 2=Medium, 3=Low) [2]: ");
        String prioStr = scanner.nextLine().trim();
        int priority = 2;
        if (!prioStr.isEmpty()) 
        {
            try 
            {
                priority = Integer.parseInt(prioStr);
                if (priority < 1 || priority > 3) {
                    priority = 2;
                }
            } catch (NumberFormatException e) 
            {
                priority = 2;
            }
        }

        manager.addTask(title, dueDate, priority);
        System.out.println("Task added.");
    }

    private static void handleComplete(TaskManager manager, Scanner scanner) 
  {
        manager.listTasks();
        System.out.print("Enter task number to mark complete: ");
        try 
        {
            int num = Integer.parseInt(scanner.nextLine().trim());
            manager.markComplete(num);
        } catch (NumberFormatException e) 
        {
            System.out.println("Please enter a valid number.");
        }
    }
}
