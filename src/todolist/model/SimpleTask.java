package todolist.model;

import java.time.LocalDate;

/**
 * An ordinary task: a title, an optional deadline and nothing else.
 *
 * <p>It is the simplest product that {@code TaskFactory} can build and it acts
 * as the reference implementation of {@link Task}.</p>
 *
 * @author To-Do List team
 */
public class SimpleTask extends Task {

    public SimpleTask(String title, String description, TaskPriority priority,
                      LocalDate dueDate) {
        super(title, description, priority, dueDate);
    }

    /** PROTOTYPE PATTERN - builds a copy of another simple task. */
    private SimpleTask(SimpleTask other) {
        super(other);
    }

    @Override
    public Task clone() {
        return new SimpleTask(this);
    }

    @Override
    public TaskType getType() {
        return TaskType.SIMPLE;
    }

    @Override
    public String getTypeDetails() {
        return "Standard task";
    }

    @Override
    public int getExtraValue() {
        return 0;
    }
}
