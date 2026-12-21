package todolist.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Base class of every task in the application.
 *
 * <p>A {@code Task} holds the data that all task types share (title,
 * description, priority, due date, status) and delegates anything
 * type-specific to its subclasses through the two abstract methods
 * {@link #getType()} and {@link #getTypeDetails()}.</p>
 *
 * <p>Every task can also be copied. That is the Prototype design pattern:
 * {@link #clone()} returns a new task built from an existing one, so a task can
 * be reproduced without the caller knowing which concrete class it belongs to.
 * The recurring task uses it to produce its next occurrence.</p>
 *
 * @author To-Do List team
 */
public abstract class Task {

    private String title;
    private String description;
    private TaskPriority priority;
    private LocalDate dueDate;

    /** True when the user marked this task as important. Saved with the task. */
    private boolean starred;

    /** The day the task was created. Shown on the task page. */
    private LocalDate createdDate;

    /**
     * The colour the user picked for this task, as one of the names of the
     * palette in the interface. {@code null} means "no choice": the task is then
     * drawn in the colour of its urgency.
     */
    private String colour;

    /** Current status: Pending, In Progress or Completed. */
    private TaskStatus status;

    /**
     * @param title       short name of the task (never empty)
     * @param description longer explanation, may be empty
     * @param priority    importance level
     * @param dueDate     deadline, or {@code null} when the task has none
     */
    protected Task(String title, String description, TaskPriority priority,
                   LocalDate dueDate) {
        this.title = title == null ? "" : title.trim();
        this.description = description == null ? "" : description.trim();
        this.priority = priority == null ? TaskPriority.MEDIUM : priority;
        this.dueDate = dueDate;
        this.createdDate = LocalDate.now();
        // Every task starts life in the Pending status.
        this.status = TaskStatus.PENDING;
    }

    /**
     * PROTOTYPE PATTERN - the copy constructor.
     *
     * <p>Builds a task from an existing one: every field is read from the
     * original, so a copy needs no knowledge of how the original was created.
     * The concrete classes call it from their own copy constructors, which is
     * what lets {@link #clone()} return the right subclass.</p>
     *
     * @param other the task to copy
     */
    protected Task(Task other) {
        this.title = other.title;
        this.description = other.description;
        this.priority = other.priority;
        this.dueDate = other.dueDate;
        this.starred = other.starred;
        this.createdDate = other.createdDate;
        this.colour = other.colour;
        this.status = other.status;
    }

    // ------------------------------------------------------------------
    // Abstract part: each concrete task type fills these in
    // ------------------------------------------------------------------

    /** Which kind of task this is - used by the factory, the GUI and saving. */
    public abstract TaskType getType();

    /**
     * PROTOTYPE PATTERN - returns a copy of this task.
     *
     * <p>Each concrete class answers with its own copy constructor, so the copy
     * keeps the type of the original and the caller never writes {@code new}.</p>
     *
     * @return a new task holding the same values as this one
     */
    public abstract Task clone();

    /** One short sentence describing what makes this type special. */
    public abstract String getTypeDetails();

    /**
     * The type-specific number (hours for an urgent task, days for a recurring
     * one, 0 for a simple one). It is stored with the task so a saved project
     * can be rebuilt exactly as it was.
     */
    public abstract int getExtraValue();

    // ------------------------------------------------------------------
    // The status of the task
    // ------------------------------------------------------------------

    /**
     * Moves the task to its next status:
     * Pending -> In Progress -> Completed -> Pending.
     */
    public void advanceStatus() {
        status = status.next();
    }

    public TaskStatus getStatus() {
        return status;
    }

    /** Used when a saved task is restored from the file. */
    public void setStatus(TaskStatus status) {
        if (status != null) {
            this.status = status;
        }
    }

    /** One sentence about the current status, shown on the task page. */
    public String getStatusHint() {
        return status.getHint();
    }

    public boolean isCompleted() {
        return getStatus() == TaskStatus.COMPLETED;
    }

    // ------------------------------------------------------------------
    // Plain data accessors
    // ------------------------------------------------------------------


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        if (priority != null) {
            this.priority = priority;
        }
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isStarred() {
        return starred;
    }

    public void setStarred(boolean starred) {
        this.starred = starred;
    }

    /** The colour chosen for this task, or null when it follows its urgency. */
    public String getColour() {
        return colour;
    }

    public void setColour(String colour) {
        this.colour = (colour == null || colour.trim().isEmpty()) ? null : colour.trim();
    }

    /** The day this task was created, or null for a task from an older file. */
    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }


    // ------------------------------------------------------------------
    // Derived values used by the GUI
    // ------------------------------------------------------------------

    /** True when the due date has passed and the task is still not finished. */
    public boolean isOverdue() {
        return dueDate != null && !isCompleted() && dueDate.isBefore(LocalDate.now());
    }

    /** Days left until the due date (negative when overdue, huge when none). */
    public long getDaysUntilDue() {
        return dueDate == null ? Long.MAX_VALUE : ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    /**
     * Human readable due-date text for the task card, for example
     * "Due today", "Overdue by 2 days" or "Due in 5 days".
     */
    public String getDueLabel() {
        if (dueDate == null) {
            return "No due date";
        }
        long days = getDaysUntilDue();
        if (isCompleted()) {
            return "Was due " + dueDate.format(
                    java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy"));
        }
        if (days < 0) {
            long late = Math.abs(days);
            return "Overdue by " + late + (late == 1 ? " day" : " days");
        }
        if (days == 0) {
            return "Due today";
        }
        if (days == 1) {
            return "Due tomorrow";
        }
        return "Due in " + days + " days";
    }

    @Override
    public String toString() {
        return title;
    }
}
