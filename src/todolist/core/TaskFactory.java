package todolist.core;

import java.time.LocalDate;

import todolist.model.RecurringTask;
import todolist.model.SimpleTask;
import todolist.model.Task;
import todolist.model.TaskPriority;
import todolist.model.TaskType;
import todolist.model.UrgentTask;

/**
 * FACTORY METHOD PATTERN (one static method with a switch).
 *
 * <p>Every task in the application is created through
 * {@link #create(TaskType, String, String, TaskPriority, LocalDate, String, int)}.
 * The GUI only knows the {@link Task} interface and a {@link TaskType} constant;
 * it never writes {@code new UrgentTask(...)} itself.</p>
 *
 * <p>That gives three concrete benefits:</p>
 * <ol>
 *   <li><b>One place to change.</b> If the constructor of {@code UrgentTask}
 *       ever changes, only this class has to be updated.</li>
 *   <li><b>No scattered conditionals.</b> The "which subclass do I need?"
 *       decision lives in exactly one {@code switch}.</li>
 *   <li><b>Sensible defaults.</b> The factory can fill in values the user did
 *       not type (a 24 hour window for urgent tasks, a 7 day interval for
 *       recurring ones) so no object is ever created half-initialised.</li>
 * </ol>
 *
 * @author To-Do List team
 */
public final class TaskFactory {

    /** Utility class: never instantiated. */
    private TaskFactory() {
    }

    /**
     * Creates the right kind of task for the given type.
     *
     * @param type        which concrete class to build
     * @param title       task title
     * @param description longer text, may be empty
     * @param priority    importance, may be {@code null} for the default
     * @param dueDate     deadline, may be {@code null}
     * @param extra       hours for URGENT, days for RECURRING, ignored for
     *                    SIMPLE; values of zero or less mean "use the default"
     * @return a fully initialised task
     */
    public static Task create(TaskType type, String title, String description,
                              TaskPriority priority, LocalDate dueDate, int extra) {
        TaskType actual = (type == null) ? TaskType.SIMPLE : type;
        TaskPriority actualPriority = (priority == null) ? TaskPriority.MEDIUM : priority;

        switch (actual) {
            case URGENT:
                return new UrgentTask(title, description, actualPriority, dueDate,
                        extra > 0 ? extra : UrgentTask.DEFAULT_HOURS);
            case RECURRING:
                return new RecurringTask(title, description, actualPriority, dueDate,
                        extra > 0 ? extra : RecurringTask.DEFAULT_INTERVAL_DAYS);
            case SIMPLE:
            default:
                return new SimpleTask(title, description, actualPriority, dueDate);
        }
    }

}
