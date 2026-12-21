package todolist.core;

import java.time.LocalDate;

import todolist.model.Task;
import todolist.model.TaskPriority;
import todolist.model.TaskStatus;
import todolist.model.TaskType;

/**
 * ADAPTER PATTERN - the row of the current file layout.
 *
 * <p>The columns of a line written by this version of the program, in order:</p>
 *
 * <pre>
 * 0 type   1 title   2 description   3 priority   4 due date
 * 5 status   6 extra (hours or days)   7 star   8 created   9 colour
 * </pre>
 *
 * <p>Columns 7 to 9 were added one after the other, so an older line may simply
 * stop earlier; every one of them is read only when it is there.</p>
 *
 * @author To-Do List team
 */
public final class SavedTaskRow implements TaskRow {

    private final String[] parts;

    /**
     * @param parts the columns of one saved line
     */
    public SavedTaskRow(String[] parts) {
        this.parts = parts;
    }

    @Override
    public boolean isLegacy() {
        return false;
    }

    @Override
    public Task toTask() {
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

        // The star was added later, so an older line has no column for it.
        if (parts.length > 7) {
            task.setStarred("1".equals(parts[7].trim()));
        }
        // The creation date came after the star, so it is optional too.
        if (parts.length > 8 && !parts[8].trim().isEmpty()) {
            try {
                task.setCreatedDate(LocalDate.parse(parts[8].trim()));
            } catch (RuntimeException ignored) {
                // A date that cannot be read is simply not shown.
            }
        }
        // The colour came last, so a line written before it has no column.
        if (parts.length > 9 && !parts[9].trim().isEmpty()) {
            task.setColour(parts[9].trim());
        }
        return task;
    }
}
