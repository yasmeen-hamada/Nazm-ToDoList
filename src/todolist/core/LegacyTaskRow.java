package todolist.core;

/**
 * ADAPTER PATTERN - the Adaptee.
 *
 * <p>A line of the older file format, exactly as it was written: the sixth
 * column is the name of the person the task was assigned to, and the status,
 * the extra value, the star, the creation date and the colour follow one place
 * further along than they do today.</p>
 *
 * <p>This class keeps that line in the shape it was found in. It deliberately
 * offers nothing the loader can use directly - that is the whole point of the
 * pattern: the old format is not changed, it is adapted.</p>
 *
 * @author To-Do List team
 */
public final class LegacyTaskRow {

    private final String[] columns;

    /**
     * @param columns the columns of one saved line, in the old order
     */
    public LegacyTaskRow(String[] columns) {
        this.columns = columns;
    }

    /** The columns as they were saved, in the old order. */
    public String[] getColumns() {
        return columns;
    }

    /** How many columns this line has. */
    public int size() {
        return columns.length;
    }

    /** The person the task used to be assigned to, or an empty string. */
    public String getAssignee() {
        return columns.length > 5 && columns[5] != null ? columns[5].trim() : "";
    }
}
