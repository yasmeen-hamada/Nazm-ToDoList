package todolist.core;

import java.time.LocalDate;

import todolist.model.Task;
import todolist.model.TaskPriority;
import todolist.model.TaskStatus;
import todolist.model.TaskType;

/**
 * One line of the saved file, read as a task.
 *
 * <p>The file keeps one task per line with the columns separated by tabs, and
 * this class is the only place that knows what those columns mean. The loader in
 * {@code ToDoManager} hands it the columns of a line and gets a task back, so
 * the format stays out of the task list. There is no pattern here: the columns
 * are read in order and the optional ones are left at their defaults when they
 * are not there.</p>
 *
 * <p>The columns of a line, in order:</p>
 *
 * <pre>
 * 0 type   1 title   2 description   3 priority   4 due date
 * 5 status   6 extra (hours or days)   7 star   8 created   9 colour
 * </pre>
 *
 * @author To-Do List team
 */
public final class TaskLine {

    /** The class only holds reading code, so it is never created. */
    private TaskLine() {
    }

    /**
     * Builds the task described by one saved line.
     *
     * @param parts the columns of the line, already split on tabs
     * @return a task ready to be put in the list
     * @throws RuntimeException when the line does not describe a task
     */
    public static Task read(String[] parts) {
        TaskType type = TaskType.valueOf(parts[0].trim());
        String title = parts[1];
        String description = parts[2];
        TaskPriority priority = TaskPriority.valueOf(parts[3].trim());
        LocalDate due = parts[4].trim().isEmpty() ? null : LocalDate.parse(parts[4].trim());

        int extra = 0;
        if (parts.length > 6) {
            try {
                extra = Integer.parseInt(parts[6].trim());
            } catch (NumberFormatException ignored) {
                // A number that cannot be read falls back to the default.
                extra = 0;
            }
        }

        Task task = TaskFactory.create(type, title, description, priority, due, extra);
        task.setStatus(TaskStatus.valueOf(parts[5].trim()));

        // The star is optional, so the column is read only when it is there.
        if (parts.length > 7) {
            task.setStarred("1".equals(parts[7].trim()));
        }
        // The creation date is optional too.
        if (parts.length > 8 && !parts[8].trim().isEmpty()) {
            try {
                task.setCreatedDate(LocalDate.parse(parts[8].trim()));
            } catch (RuntimeException ignored) {
                // A date that cannot be read is simply not shown.
            }
        }
        // The colour is the last column, and it is optional as well.
        if (parts.length > 9 && !parts[9].trim().isEmpty()) {
            task.setColour(parts[9].trim());
        }
        return task;
    }
}
