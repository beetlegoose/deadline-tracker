import java.time.LocalDate;

public class Task
{
    private final String title;
    private final LocalDate dueDate;
    private boolean completed;
    private final int priority; // 1 = High, 2 = Medium, 3 = Low

    public Task(String title, LocalDate dueDate, int priority)
    {
        this(title, dueDate, false, priority);
    }

    // used when loading from file, where the saved completed state must be restored.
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
        String status = completed ? "[X]" : "[ ]";
        // LocalDate.toString() is already yyyy-MM-dd, so no formatter is needed.
        return String.format("%s %-12s %-10s %s", status, dueDate, getPriorityLabel(), title);
    }

    // format used when saving to file. Titles must not contain "|" (checked in Main).
    public String toFileString()
    {
        return title + "|" + dueDate + "|" + completed + "|" + priority;
    }
}
