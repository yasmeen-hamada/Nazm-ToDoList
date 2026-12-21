package todolist.core;

import todolist.model.Task;

/**
 * ADAPTER PATTERN - the Adapter.
 *
 * <p>Makes a line of the older file format usable as a {@link TaskRow}. It holds
 * the old line ({@link LegacyTaskRow}) and does one job: put the columns back in
 * the order the current layout expects by dropping the retired column that
 * held the assignee. The rest of the reading is then the same code that reads a
 * new line, so the rules for the two layouts cannot drift apart.</p>
 *
 * <p>The assignee itself is not lost silently: it is simply not part of a task
 * any more, which is why the column was retired.</p>
 *
 * @author To-Do List team
 */
public final class LegacyTaskRowAdapter implements TaskRow {

    private final LegacyTaskRow legacyRow;

    /**
     * @param legacyRow the line in the old layout
     */
    public LegacyTaskRowAdapter(LegacyTaskRow legacyRow) {
        this.legacyRow = legacyRow;
    }

    @Override
    public boolean isLegacy() {
        return true;
    }

    @Override
    public Task toTask() {
        return new SavedTaskRow(columnsInCurrentOrder()).toTask();
    }

    /**
     * The same columns with the retired assignee column removed.
     *
     * <p>The first five columns did not move, and everything from the seventh
     * one on moves back by one place.</p>
     *
     * @return the columns in the order of the current layout
     */
    private String[] columnsInCurrentOrder() {
        String[] old = legacyRow.getColumns();
        String[] now = new String[Math.max(0, old.length - 1)];
        int unchanged = Math.min(5, old.length);
        for (int i = 0; i < unchanged; i++) {
            now[i] = old[i];
        }
        for (int i = 6; i < old.length; i++) {
            now[i - 1] = old[i];
        }
        return now;
    }
}
