package todolist.model;

import java.awt.Color;

/**
 * The three priority levels a task can have.
 *
 * <p>Each constant carries its own display label, its colour (so the GUI never
 * has to "know" which colour belongs to which priority) and a numeric weight
 * that the sort order in {@code ToDoManager} uses to put the most important
 * tasks first.</p>
 *
 * @author To-Do List team
 */
public enum TaskPriority {

    /** Low importance - can wait. */
    LOW("Low", new Color(0x4E, 0x7A, 0x6A), 1),

    /** Normal importance - the default for every new task. */
    MEDIUM("Medium", new Color(0xC0, 0x8A, 0x2E), 2),

    /** High importance - should be done first. */
    HIGH("High", new Color(0xC2, 0x4A, 0x3A), 3);

    private final String label;
    private final Color color;
    private final int weight;

    TaskPriority(String label, Color color, int weight) {
        this.label = label;
        this.color = color;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public Color getColor() {
        return color;
    }

    /** Higher number means more important. Used by the priority order in {@code ToDoManager}. */
    public int getWeight() {
        return weight;
    }


    /** The combo box in the GUI shows the friendly label, not the enum name. */
    @Override
    public String toString() {
        return label;
    }
}
