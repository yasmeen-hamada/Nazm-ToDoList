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
 * are read in order and the ones an older file does not have are simply left at
 * their defaults.</p>
 *
 * <p>The columns of a line written by this version of the program, in order:</p>
 *
 * <pre>
 * 0 type   1 title   2 description   3 priority   4 due date
 * 5 status   6 extra (hours or days)   7 star   8 created   9 colour
 * </pre>

 * <p>Columns 7 to 9 were added one after the other, so an older line may simply
 * stop earlier; every one of them is read only when it is there.</p>
 *
 * <p>The format changed once as well. Older files kept the name of the person a
 * task was assigned to in the sixth column, so in those lines the status and
 * everything after it sits one place further along. Such a line is read by
 * dropping that one column and then following exactly the same steps as a
 * current line, so the two layouts cannot be read in two different ways.</p>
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
        String[] current = isOlderLayout(parts) ? withoutAssigneeColumn(parts) : parts;
        TaskType type = TaskType.valueOf(current[0].trim());
        String title = current[1];
        String description = current[2];
        TaskPriority priority = TaskPriority.valueOf(current[3].trim());
        LocalDate due = current[4].trim().isEmpty() ? null : LocalDate.parse(current[4].trim());

        int extra = 0;
        if (current.length > 6) {
            try {
                extra = Integer.parseInt(current[6].trim());
            } catch (NumberFormatException ignored) {
                // A number that cannot be read falls back to the default.
                extra = 0;
            }
        }

        Task task = TaskFactory.create(type, title, description, priority, due, extra);
        task.setStatus(TaskStatus.valueOf(current[5].trim()));

        // The star was added later, so an older line has no column for it.
        if (current.length > 7) {
            task.setStarred("1".equals(current[7].trim()));
        }
        // The creation date came after the star, so it is optional too.
        if (current.length > 8 && !current[8].trim().isEmpty()) {
            try {
                task.setCreatedDate(LocalDate.parse(current[8].trim()));
            } catch (RuntimeException ignored) {
                // A date that cannot be read is simply not shown.
            }
        }
        // The colour came last, so a line written before it has no column.
        if (current.length > 9 && !current[9].trim().isEmpty()) {
            task.setColour(current[9].trim());
        }
        return task;
    }

    /**
     * True when the line was written before the assignee column was retired.
     *
     * <p>A line of the current layout has the status in the sixth column; an
     * older line has the name of the person there instead, which is how the two
     * are told apart.</p>
     *
     * @param parts the columns of one saved line
     * @return true when the columns after the fifth are one place further along
     */
    public static boolean isOlderLayout(String[] parts) {
        if (parts.length <= 5) {
            return false;
        }
        String sixth = parts[5] == null ? "" : parts[5].trim();
        for (TaskStatus status : TaskStatus.values()) {
            if (status.name().equals(sixth)) {
                return false;
            }
        }
        return true;
    }

    /**
     * The same columns with the retired assignee column removed. The first five
     * did not move, and everything from the seventh one on moves back by one
     * place.
     *
     * @param parts the columns of a line in the older layout
     * @return the columns in the order of the current layout
     */
    private static String[] withoutAssigneeColumn(String[] parts) {
        String[] current = new String[Math.max(0, parts.length - 1)];
        int unchanged = Math.min(5, parts.length);
        for (int i = 0; i < unchanged; i++) {
            current[i] = parts[i];
        }
        for (int i = 6; i < parts.length; i++) {
            current[i - 1] = parts[i];
        }
        return current;
    }
}
