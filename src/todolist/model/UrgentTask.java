package todolist.model;

import java.time.LocalDate;

/**
 * A task that has to be finished inside a short window of hours.
 *
 * <p>The window is stored in the task itself ({@link #getDeadlineHours()}),
 * which is what makes this class different from a {@link SimpleTask}. The
 * factory gives an urgent task a high priority by default, because that is the
 * whole point of marking something urgent.</p>
 *
 * @author To-Do List team
 */
public class UrgentTask extends Task {

    /** Used when the user does not type a window. */
    public static final int DEFAULT_HOURS = 24;

    private int deadlineHours;

    public UrgentTask(String title, String description, TaskPriority priority,
                      LocalDate dueDate, int deadlineHours) {
        super(title, description, priority, dueDate);
        this.deadlineHours = deadlineHours > 0 ? deadlineHours : DEFAULT_HOURS;
    }

    /** PROTOTYPE PATTERN - builds a copy of another urgent task. */
    private UrgentTask(UrgentTask other) {
        super(other);
        this.deadlineHours = other.deadlineHours;
    }

    @Override
    public Task clone() {
        return new UrgentTask(this);
    }

    public int getDeadlineHours() {
        return deadlineHours;
    }

    public void setDeadlineHours(int deadlineHours) {
        if (deadlineHours > 0) {
            this.deadlineHours = deadlineHours;
        }
    }

    @Override
    public TaskType getType() {
        return TaskType.URGENT;
    }

    @Override
    public String getTypeDetails() {
        return "Must be finished within " + deadlineHours + " h";
    }

    @Override
    public int getExtraValue() {
        return deadlineHours;
    }
}
