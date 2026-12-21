package todolist.core;

import todolist.model.Task;
import todolist.model.TaskStatus;

/**
 * ADAPTER PATTERN - the Target.
 *
 * <p>One saved row of the task file, seen as one thing: "give me the task this
 * line describes". The loader in {@code ToDoManager} asks for that and nothing
 * else, so it does not matter which of the two layouts the line was written in.
 * </p>
 *
 * <p>The file format changed once. Older files kept the name of the person a
 * task was assigned to in the sixth column; that column is gone, so an old line
 * has every column after it one place further along than a new line. Rather
 * than teaching the loader both layouts, the old line is wrapped in
 * {@link LegacyTaskRowAdapter}, which presents it through this interface.</p>
 *
 * @author To-Do List team
 */
public interface TaskRow {

    /**
     * Builds the task described by this row.
     *
     * @return a task ready to be put in the list
     */
    Task toTask();

    /** True when this row was written in the older layout and had to be adapted. */
    boolean isLegacy();

    /**
     * Chooses the right kind of row for a saved line.
     *
     * <p>A line of the current layout has the status in the sixth column. A line
     * of the older layout has the name of the person there instead, which is how
     * the two are told apart.</p>
     *
     * @param parts the columns of one saved line
     * @return the row object that knows how to read it
     */
    static TaskRow of(String[] parts) {
        if (parts.length > 5) {
            String sixth = parts[5] == null ? "" : parts[5].trim();
            for (TaskStatus status : TaskStatus.values()) {
                if (status.name().equals(sixth)) {
                    return new SavedTaskRow(parts);
                }
            }
            return new LegacyTaskRowAdapter(new LegacyTaskRow(parts));
        }
        return new SavedTaskRow(parts);
    }
}
