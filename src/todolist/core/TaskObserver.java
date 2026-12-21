package todolist.core;

/**
 * OBSERVER PATTERN - the observer interface.
 *
 * <p>Anything that wants to know when the task list changes implements this
 * interface and registers itself with {@link ToDoManager}. The manager only
 * knows this interface, never the GUI or the notification service, so new
 * listeners can be added without touching the manager.</p>
 *
 * <p>In this project there are two observers: the main window (it redraws the
 * list and the counters) and the {@link NotificationService} (it shows a short
 * message in the bottom bar).</p>
 *
 * @author To-Do List team
 */
public interface TaskObserver {

    /**
     * Called by the manager after the task list has changed.
     *
     * @param event what happened, and to which task
     */
    void onTasksChanged(TaskEvent event);
}
