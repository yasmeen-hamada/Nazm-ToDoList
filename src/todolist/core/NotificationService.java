package todolist.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * SINGLETON PATTERN (second use) + OBSERVER PATTERN (a second observer).
 *
 * <p>This class turns task events into short human sentences and passes them to
 * whoever is listening - in the running program, the bottom bar of the main
 * window. It is a Singleton because there is one place where messages are
 * produced, and a second instance would only mean two competing message
 * streams.</p>
 *
 * <p>Notice how it is wired: {@code ToDoManager} does not know that a
 * notification service exists. It just notifies its observers, and this class
 * happens to be one of them. That is the whole point of the Observer pattern.</p>
 *
 * @author To-Do List team
 */
public final class NotificationService implements TaskObserver {

    private static NotificationService instance;

    /** Anything that can display a message, for example the main window. */
    private final List<Consumer<String>> listeners = new ArrayList<Consumer<String>>();

    private NotificationService() {
    }

    /** SINGLETON - one message producer for the whole program. */
    public static synchronized NotificationService getInstance() {
        if (instance == null) {
            instance = new NotificationService();
        }
        return instance;
    }

    /** Registers a place where messages should be shown. */
    public void addListener(Consumer<String> listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @Override
    public void onTasksChanged(TaskEvent event) {
        String message = describe(event);
        if (message == null) {
            return;
        }
        for (Consumer<String> listener : new ArrayList<Consumer<String>>(listeners)) {
            listener.accept(message);
        }
    }

    /** Turns an event into one short sentence for the user. */
    private String describe(TaskEvent event) {
        TaskEvent.Kind kind = event.getKind();
        String title = event.getTask() == null ? "" : event.getTask().getTitle();

        switch (kind) {
            case ADDED:
                return "Task added: " + title;
            case UPDATED:
                return "Task updated: " + title;
            case DELETED:
                return "Task deleted: " + title;
            case STATUS_CHANGED:
                return title + " is now " + event.getTask().getStatus().getLabel();
            case RELOADED:
            default:
                return null;
        }
    }
}
