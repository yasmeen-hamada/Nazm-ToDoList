package todolist.model;

import java.awt.Color;

/**
 * The three statuses a task can be in.
 *
 * <p>Each constant knows three things about itself: its label, its display
 * colours and the status that follows it. Keeping the colours and the workflow
 * here means the GUI can paint a status pill, and the task can move forward,
 * without containing a single {@code if (status == ...)} statement.</p>
 *
 * @author To-Do List team
 */
public enum TaskStatus {

    PENDING("Pending", new Color(0x8A, 0x5E, 0x14), new Color(0xF9, 0xEF, 0xD5),
            "Not started yet - click the status to start working on it"),
    IN_PROGRESS("In Progress", new Color(0x4C, 0x5E, 0x8E), new Color(0xE9, 0xEA, 0xF3),
            "Work in progress - click the status when the task is finished"),
    COMPLETED("Completed", new Color(0x3E, 0x6A, 0x52), new Color(0xE6, 0xF0, 0xE2),
            "Finished - click the status to reopen the task");

    private final String label;
    private final Color textColor;
    private final Color softColor;
    private final String hint;

    TaskStatus(String label, Color textColor, Color softColor, String hint) {
        this.label = label;
        this.textColor = textColor;
        this.softColor = softColor;
        this.hint = hint;
    }

    /**
     * The status that follows this one. A finished task starts again, so the
     * three statuses form one loop and no status is a dead end.
     *
     * @return the next status
     */
    public TaskStatus next() {
        switch (this) {
            case PENDING:
                return IN_PROGRESS;
            case IN_PROGRESS:
                return COMPLETED;
            case COMPLETED:
            default:
                return PENDING;
        }
    }

    /** One sentence about this status, shown on the task page. */
    public String getHint() {
        return hint;
    }

    public String getLabel() {
        return label;
    }

    /** Strong colour, used for text and small accents. */
    public Color getTextColor() {
        return textColor;
    }

    /** Pale version of the same colour, used as the pill background. */
    public Color getSoftColor() {
        return softColor;
    }

    @Override
    public String toString() {
        return label;
    }
}
