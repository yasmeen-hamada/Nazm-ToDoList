package todolist.model;

import java.time.LocalDate;

/**
 * A task that comes back on a fixed interval, for example a weekly team
 * meeting or a daily stand-up.
 *
 * <p>When a recurring task is completed, {@code ToDoManager} asks
 * {@link #createNextOccurrence()} for a fresh copy with the due date pushed
 * forward. The copy is made with the Prototype pattern - the task is cloned and
 * then changed - so the next occurrence keeps everything that describes the
 * task (title, description, priority, colour) and only the date and the status
 * are reset. It starts again in the Pending state, which is exactly the
 * behaviour a user expects from a repeating task.</p>
 *
 * @author To-Do List team
 */
public class RecurringTask extends Task {

    /** Used when the user does not type an interval. */
    public static final int DEFAULT_INTERVAL_DAYS = 7;

    private int repeatEveryDays;

    public RecurringTask(String title, String description, TaskPriority priority,
                         LocalDate dueDate, int repeatEveryDays) {
        super(title, description, priority, dueDate);
        this.repeatEveryDays = repeatEveryDays > 0 ? repeatEveryDays : DEFAULT_INTERVAL_DAYS;
    }

    /** PROTOTYPE PATTERN - builds a copy of another recurring task. */
    private RecurringTask(RecurringTask other) {
        super(other);
        this.repeatEveryDays = other.repeatEveryDays;
    }

    @Override
    public Task clone() {
        return new RecurringTask(this);
    }

    public int getRepeatEveryDays() {
        return repeatEveryDays;
    }

    public void setRepeatEveryDays(int repeatEveryDays) {
        if (repeatEveryDays > 0) {
            this.repeatEveryDays = repeatEveryDays;
        }
    }

    @Override
    public TaskType getType() {
        return TaskType.RECURRING;
    }

    @Override
    public String getTypeDetails() {
        return "Repeats every " + repeatEveryDays + (repeatEveryDays == 1 ? " day" : " days");
    }

    @Override
    public int getExtraValue() {
        return repeatEveryDays;
    }

    /**
     * Builds the next occurrence of this task: the task is copied (Prototype),
     * then the copy is changed - due date moved forward by the interval, status
     * back to Pending, star cleared and the creation date set to today.
     *
     * <p>Copying instead of building a new task from the getters keeps the
     * fields that are easy to forget, such as the colour the user picked.</p>
     *
     * @return the next occurrence, ready to be added to the list
     */
    public RecurringTask createNextOccurrence() {
        RecurringTask next = (RecurringTask) clone();
        LocalDate base = getDueDate() == null ? LocalDate.now() : getDueDate();
        next.setDueDate(base.plusDays(repeatEveryDays));
        next.setStatus(TaskStatus.PENDING);
        next.setStarred(false);
        next.setCreatedDate(LocalDate.now());
        return next;
    }
}
