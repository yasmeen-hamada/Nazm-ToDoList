package todolist.core;

import todolist.model.Task;

/**
 * OBSERVER PATTERN - the event object that travels from the subject
 * ({@link ToDoManager}) to every registered observer.
 *
 * <p>Passing a small event object instead of just calling
 * {@code refresh()} means an observer can react differently to different
 * changes: the notification service turns an event into a sentence, while the
 * main window simply redraws.</p>
 *
 * @author To-Do List team
 */
public final class TaskEvent {

    /** The kind of change that happened. */
    public enum Kind {
        /** A new task was added to the list. */
        ADDED,
        /** An existing task was edited. */
        UPDATED,
        /** A task was removed from the list. */
        DELETED,
        /** A task moved to another status. */
        STATUS_CHANGED,
        /** The whole list was replaced (used while loading from disk). */
        RELOADED
    }

    private final Kind kind;
    private final Task task;

    public TaskEvent(Kind kind, Task task) {
        this.kind = kind;
        this.task = task;
    }

    public Kind getKind() {
        return kind;
    }

    /** The task the change is about, or {@code null} for a full reload. */
    public Task getTask() {
        return task;
    }
}
