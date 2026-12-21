package todolist.model;

/**
 * The kinds of task the application can create.
 *
 * <p>This enum is what the user picks in the "Type" combo box and what
 * {@code TaskFactory} switches on to decide which concrete {@link Task}
 * subclass to build. Adding a new kind of task therefore means adding one
 * constant here, one subclass, and one line in the factory - no other class
 * has to change.</p>
 *
 * @author To-Do List team
 */
public enum TaskType {

    /** An ordinary task with no extra rules. */
    SIMPLE("Simple"),

    /** A task with a hard deadline measured in hours. */
    URGENT("Urgent"),

    /** A task that comes back on a fixed interval. */
    RECURRING("Recurring");

    private final String label;

    TaskType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
