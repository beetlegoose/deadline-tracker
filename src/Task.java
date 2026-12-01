import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Task 
{
    private String title;
    private LocalDate dueDate;
    private boolean completed;
    private int priority; // 1 = High, 2 = Medium, 3 = Low

    public Task(String title, LocalDate dueDate, int priority) 
    {
        this.title = title;
        this.dueDate = dueDate;
        this.completed = false;
        this.priority = priority;
    }

    // constructor is used when loading from file
    public Task(String title, LocalDate dueDate, boolean completed, int priority) 
    {
        this.title = title;
        this.dueDate = dueDate;
        this.completed = completed;
        this.priority = priority;
    }

    public String getTitle() 
    {
        return title;
    }

    public LocalDate getDueDate() 
    {
        return dueDate;
    }

    public boolean isCompleted() 
    {
        return completed;
    }

    public void setCompleted(boolean completed) 
    {
        this.completed = completed;
    }

    public int getPriority() 
    {
        return priority;
    }

    public String getPriorityLabel() 
    {
        switch (priority) 
        {
            case 1: return "High";
            case 2: return "Medium";
            default: return "Low";
        }
    }

    @Override
    public String toString() 
    {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String status = completed ? "[X]" : "[ ]";
        return String.format("%s %-12s %-10s %s", status, dueDate.format(fmt), getPriorityLabel(), title);
    }

    // format used when saving to file
    public String toFileString() 
    {
        return title + "|" + dueDate + "|" + completed + "|" + priority;
    }
}
