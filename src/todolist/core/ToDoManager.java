package todolist.core;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import todolist.model.RecurringTask;
import todolist.model.Task;
import todolist.model.TaskPriority;
import todolist.model.TaskStatus;
import todolist.model.TaskType;

/**
 * SINGLETON PATTERN + OBSERVER PATTERN (the subject).
 *
 * <p>There must be exactly one task list in the whole application: if two
 * windows ever held two different lists, a task added in one would silently
 * disappear in the other. {@code ToDoManager} guarantees that by keeping its
 * constructor private and exposing one lazily created instance through
 * {@link #getInstance()}.</p>
 *
 * <p>The class is also the <em>subject</em> of the Observer pattern: every change
 * goes through one of its public methods, and each of those methods ends by
 * notifying the registered {@link TaskObserver}s. The GUI therefore never has to
 * remember to refresh itself - it is told.</p>
 *
 * <p>Tasks are saved to a small text file in the user's home folder
 * ({@code ~/.todolist-app/tasks.tsv}) after every change, so closing and
 * reopening the program keeps the list. If the file cannot be read the program
 * simply starts with a set of demo tasks instead of crashing.</p>
 *
 * <p>The manager never touches that file itself. It talks to a {@link TaskStore},
 * and the store it is given is a {@link BackupTaskStore} wrapped around a
 * {@link FileTaskStore}: the manager stays free of file handling, and a second
 * kind of storage could be added without touching this class. The decorator adds
 * one thing of its own, a copy of the file from before every save, and the
 * manager does not have to know that it is there.</p>
 *
 * @author To-Do List team
 */
public final class ToDoManager {

    /**
     * The two orders the task list can be shown in - the two chips next to the
     * search box. The comparison for each one is a private method of this
     * class, so the order of the list is decided in one place.
     */
    public enum SortOrder {

        /** Most important task first. */
        PRIORITY,

        /** The nearest deadline first. */
        DUE_DATE
    }

    /** The one and only instance - created the first time it is asked for. */
    private static ToDoManager instance;

    private final List<Task> tasks = new ArrayList<Task>();
    /**
     * The recurring tasks that have already produced their next copy. It is kept
     * by identity and never saved: its only job is to stop one occurrence of a
     * repeating task from adding a second copy of itself when it is ticked,
     * unticked and ticked again.
     */
    private final Set<Task> spawned = Collections.newSetFromMap(new IdentityHashMap<Task, Boolean>());
    private final List<TaskObserver> observers = new ArrayList<TaskObserver>();
    /** The store the list is saved in: a FileTaskStore with a BackupTaskStore around it. */
    private final TaskStore store;

    /** While loading from disk we do not want to fire an event per task. */
    private boolean silent = true;

    /** True when the file that was read came from an older version. */
    private boolean legacyFile;

    /** The name the user asked the program to call her, or an empty string. */
    private String userName = "";

    /** The day this list was started, kept so the profile page can show it. */
    private LocalDate startedOn = LocalDate.now();

    /**
     * Private constructor: nobody outside this class can create a manager.
     * This is what makes the Singleton real rather than a convention.
     */
    private ToDoManager() {
        String home = System.getProperty("user.home", ".");
        Path file = Paths.get(home, ".todolist-app", "tasks.tsv");
        // The decorator goes around the real store: every save first keeps a copy
        // of the file as it was, and then FileTaskStore writes the new text.
        store = new BackupTaskStore(new FileTaskStore(file), file);
        if (!load()) {
            seedDemoTasks();
        }
        silent = false;
        if (legacyFile) {
            // An older file was read: it has loaded correctly, and writing it
            // back in the current format drops the columns that no longer exist.
            save();
        }
    }

    /**
     * SINGLETON - the single access point to the task list.
     *
     * <p>{@code synchronized} so that two threads asking for the first time at
     * the same moment cannot create two managers.</p>
     */
    public static synchronized ToDoManager getInstance() {
        if (instance == null) {
            instance = new ToDoManager();
        }
        return instance;
    }

    // ------------------------------------------------------------------
    // Observer registration
    // ------------------------------------------------------------------

    public void addObserver(TaskObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }


    /**
     * Marks a task as important or clears the mark, then saves the list and
     * tells the window, so the change shows up in both views at once.
     *
     * @param task the task whose star was clicked
     */
    public void toggleStar(Task task) {
        task.setStarred(!task.isStarred());
        save();
        notifyObservers(new TaskEvent(TaskEvent.Kind.UPDATED, task));
    }

    private void notifyObservers(TaskEvent event) {
        if (silent) {
            return;
        }
        // Copy the list first: an observer is allowed to register another one.
        for (TaskObserver observer : new ArrayList<TaskObserver>(observers)) {
            observer.onTasksChanged(event);
        }
    }

    // ------------------------------------------------------------------
    // The operations the GUI is allowed to perform
    // ------------------------------------------------------------------

    /** Adds a task and tells everybody about it. */
    public void addTask(Task task) {
        if (task == null) {
            return;
        }
        tasks.add(task);
        notifyObservers(new TaskEvent(TaskEvent.Kind.ADDED, task));
        save();
    }

    /** Announces that a task's fields were edited in the dialog. */
    public void updateTask(Task task) {
        if (task == null) {
            return;
        }
        notifyObservers(new TaskEvent(TaskEvent.Kind.UPDATED, task));
        save();
    }

    /** Removes a task from the list. */
    public void deleteTask(Task task) {
        if (task != null && tasks.remove(task)) {
            notifyObservers(new TaskEvent(TaskEvent.Kind.DELETED, task));
            save();
        }
    }

    /**
     * Moves a task to its next status.
     *
     * <p>The status change itself belongs to the task
     * ({@link Task#advanceStatus()}). The manager only adds the one rule that
     * spans more than one object: a recurring task that reaches "Completed"
     * produces its next occurrence immediately.</p>
     */
    public void advanceStatus(Task task) {
        if (task == null) {
            return;
        }
        task.advanceStatus();
        publishStatusChange(task);
    }

    /**
     * Marks a task as done, or puts it back to Pending - what the tick box on a
     * card does.
     *
     * <p>The manager does not set a status itself. It keeps asking the task to
     * advance until the status it wants is reached, so the workflow stays in one
     * place: from Pending the first step is In Progress and the second one is
     * Completed, and a finished task goes back to Pending in one step. Adding a
     * status later therefore needs no change here.</p>
     *
     * @param task      the task whose box was clicked
     * @param completed true to finish the task, false to reopen it
     */
    public void setCompleted(Task task, boolean completed) {
        if (task == null || task.isCompleted() == completed) {
            return;
        }
        int guard = 0;
        while (task.isCompleted() != completed && guard++ < TaskStatus.values().length + 1) {
            task.advanceStatus();
        }
        publishStatusChange(task);
    }

    /** Tells everybody about a status change, adds the next occurrence of a
     *  recurring task, and saves the list. */
    private void publishStatusChange(Task task) {
        notifyObservers(new TaskEvent(TaskEvent.Kind.STATUS_CHANGED, task));

        if (task.isCompleted() && task instanceof RecurringTask) {
            spawnNextOccurrence((RecurringTask) task);
        }
        save();
    }

    /**
     * Adds the next copy of a recurring task that has just been finished.
     *
     * <p>This is the one place where a change to a task also adds a task, so it
     * is also the one place where a list can quietly fill up with copies of the
     * same thing. Two rules keep that from happening: an occurrence produces its
     * next copy once and once only, however often it is ticked, unticked and
     * ticked again; and a copy is never added when a pending occurrence with the
     * same title and the same date is already in the list.</p>
     *
     * @param task the recurring occurrence that has just been completed
     */
    private void spawnNextOccurrence(RecurringTask task) {
        if (!spawned.add(task)) {
            return;
        }
        // Prototype: the next occurrence is a copy of this task with the date
        // moved forward, so the colour and the other fields come along by
        // themselves and nothing has to be copied by hand here.
        RecurringTask next = task.createNextOccurrence();
        for (Task existing : tasks) {
            if (existing.getType() == TaskType.RECURRING && !existing.isCompleted()
                    && existing.getTitle().equalsIgnoreCase(next.getTitle())
                    && Objects.equals(existing.getDueDate(), next.getDueDate())) {
                return;
            }
        }
        tasks.add(next);
        notifyObservers(new TaskEvent(TaskEvent.Kind.ADDED, next));
    }

    /**
     * Re-reads the saved list and tells the window to redraw - the Refresh
     * control in the header. Nothing else changes: the filters, the sort order
     * and the page the user is on stay where they were.
     *
     * <p>If the file has gone the demo list comes back, so a Refresh can never
     * leave an empty window with no way to fill it.</p>
     */
    public void reload() {
        tasks.clear();
        spawned.clear();
        if (!load()) {
            seedDemoTasks();
        }
        notifyObservers(new TaskEvent(TaskEvent.Kind.RELOADED, null));
    }

    /** Removes every finished task in one go (used by the footer link). */
    public void clearCompleted() {
        List<Task> finished = new ArrayList<Task>();
        for (Task task : tasks) {
            if (task.isCompleted()) {
                finished.add(task);
            }
        }
        for (Task task : finished) {
            tasks.remove(task);
            notifyObservers(new TaskEvent(TaskEvent.Kind.DELETED, task));
        }
        save();
    }

    // ------------------------------------------------------------------
    // Reading the list
    // ------------------------------------------------------------------

    /**
     * Returns the tasks the user should currently see.
     *
     * @param statusFilter {@code null} for "all statuses", otherwise the only
     *                     status to keep
     * @param query        free text searched in the title and the description;
     *                     {@code null} or empty means "no search"
     * @param order        the order to show the tasks in, one of the
     *                     {@link SortOrder} values; {@code null} keeps the
     *                     insertion order
     */
    public List<Task> getTasks(TaskStatus statusFilter, String query, SortOrder order) {
        String needle = query == null ? "" : query.trim().toLowerCase();
        List<Task> result = new ArrayList<Task>();
        for (Task task : tasks) {
            if (statusFilter != null && task.getStatus() != statusFilter) {
                continue;
            }
            if (!needle.isEmpty() && !matches(task, needle)) {
                continue;
            }
            result.add(task);
        }
        if (order == SortOrder.PRIORITY) {
            sortByPriority(result);
        } else if (order == SortOrder.DUE_DATE) {
            sortByDueDate(result);
        }
        return result;
    }

    /**
     * Puts the most important task first.
     *
     * <p>High priority tasks come first; when two tasks share a priority, the
     * one with the nearer due date wins, and a task without a due date goes
     * last. Two tasks that are equal in both respects keep the order they were
     * added in, because {@code Collections.sort} is stable.</p>
     *
     * @param list the tasks to order in place
     */
    private void sortByPriority(List<Task> list) {
        Collections.sort(list, ToDoManager::compareByPriority);
    }

    /** The comparison behind {@link #sortByPriority(List)}. */
    private static int compareByPriority(Task first, Task second) {
        int byPriority = second.getPriority().getWeight() - first.getPriority().getWeight();
        if (byPriority != 0) {
            return byPriority;
        }
        if (first.getDueDate() == null && second.getDueDate() == null) {
            return first.getTitle().compareToIgnoreCase(second.getTitle());
        }
        if (first.getDueDate() == null) {
            return 1;
        }
        if (second.getDueDate() == null) {
            return -1;
        }
        return first.getDueDate().compareTo(second.getDueDate());
    }

    /**
     * Puts the nearest deadline first.
     *
     * <p>Tasks without a due date always go to the bottom of the list, and
     * tasks that share a due date are ordered by priority.</p>
     *
     * @param list the tasks to order in place
     */
    private void sortByDueDate(List<Task> list) {
        Collections.sort(list, ToDoManager::compareByDueDate);
    }

    /** The comparison behind {@link #sortByDueDate(List)}. */
    private static int compareByDueDate(Task first, Task second) {
        if (first.getDueDate() == null && second.getDueDate() == null) {
            return second.getPriority().getWeight() - first.getPriority().getWeight();
        }
        if (first.getDueDate() == null) {
            return 1;
        }
        if (second.getDueDate() == null) {
            return -1;
        }
        int byDate = first.getDueDate().compareTo(second.getDueDate());
        if (byDate != 0) {
            return byDate;
        }
        return second.getPriority().getWeight() - first.getPriority().getWeight();
    }

    private boolean matches(Task task, String needle) {
        return task.getTitle().toLowerCase().contains(needle)
                || task.getDescription().toLowerCase().contains(needle)
                || task.getType().getLabel().toLowerCase().contains(needle);
    }

    /** Total number of tasks, ignoring any filter. */
    public int getTaskCount() {
        return tasks.size();
    }

    /** Number of tasks in one status, used by the counter cards. */
    public int countByStatus(TaskStatus status) {
        int count = 0;
        for (Task task : tasks) {
            if (task.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------------
    // Saving and loading (not part of any pattern - just persistence)
    // ------------------------------------------------------------------

    /**
     * The name the program calls the user by, or an empty string when she
     * skipped the field on the opening page.
     *
     * @return the saved name
     */
    public String getUserName() {
        return userName;
    }

    /**
     * The day the list was first used, shown on the profile page.
     *
     * @return the day this list was started
     */
    public LocalDate getStartedOn() {
        return startedOn;
    }

    /**
     * Saves the name the program calls the user by. The name is optional and
     * carries no account with it: it is a label on the window and nothing else.
     *
     * @param name the name to use, or an empty string to clear it
     */
    public void setUserName(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.length() > 40) {
            clean = clean.substring(0, 40);
        }
        if (clean.equals(userName)) {
            return;
        }
        userName = clean;
        save();
    }

    private void save() {
        if (silent) {
            return;
        }
        try {
            StringBuilder text = new StringBuilder();
            text.append("#profile\t").append(clean(userName)).append('\t')
                    .append(startedOn).append('\n');
            for (Task task : tasks) {
                text.append(task.getType().name()).append('\t')
                        .append(clean(task.getTitle())).append('\t')
                        .append(clean(task.getDescription())).append('\t')
                        .append(task.getPriority().name()).append('\t')
                        .append(task.getDueDate() == null ? "" : task.getDueDate().toString()).append('\t')
                        .append(task.getStatus().name()).append('\t')
                        .append(task.getExtraValue()).append('\t')
                        .append(task.isStarred() ? "1" : "0").append('\t')
                        .append(task.getCreatedDate() == null ? "" : task.getCreatedDate().toString()).append('\t')
                        .append(task.getColour() == null ? "" : task.getColour())
                        .append('\n');
            }
            store.write(text.toString());
        } catch (IOException ex) {
            // Saving is a convenience, never a reason to stop the program.
            System.err.println("Could not save tasks: " + ex.getMessage());
        }
    }

    /** Keeps the one-line-per-task format intact. */
    private String clean(String value) {
        return value == null ? "" : value.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    /**
     * Reads the saved list. Files written by older versions of the program are
     * accepted: the lines that hold the retired columns (the name, the team
     * list, the person a task was assigned to) are skipped or ignored, and a row
     * that cannot be read is dropped instead of stopping the whole load.
     *
     * @return true when at least one task was read
     */
    private boolean load() {
        if (!store.exists()) {
            return false;
        }
        silent = true;
        try {
            List<String> lines = store.readLines();
            for (String line : lines) {
                String row = line.trim();
                if (row.isEmpty()) {
                    continue;
                }
                if (row.startsWith("#profile")) {
                    String[] profile = row.split("\t", -1);
                    if (profile.length > 1) {
                        userName = profile[1].trim();
                    }
                    if (profile.length > 2 && !profile[2].trim().isEmpty()) {
                        try {
                            startedOn = LocalDate.parse(profile[2].trim());
                        } catch (RuntimeException ignored) {
                            // A date that cannot be read is simply today.
                        }
                    }
                    continue;
                }
                if (row.startsWith("#")) {
                    // A header line from an older version: the name of the person
                    // and the list of team names used to live here.
                    legacyFile = true;
                    continue;
                }
                String[] parts = row.split("\t", -1);
                if (parts.length < 7) {
                    continue;
                }
                try {
                    // A line of an older layout is read here too: TaskLine drops
                    // the retired column first, so both layouts come back as a
                    // task through the same code.
                    if (TaskLine.isOlderLayout(parts)) {
                        legacyFile = true;
                    }
                    tasks.add(TaskLine.read(parts));
                } catch (RuntimeException skipped) {
                    // One unreadable row must not lose the rest of the list.
                    System.err.println("Skipped one saved row: " + skipped.getMessage());
                }
            }
            return !tasks.isEmpty();
        } catch (Exception ex) {
            System.err.println("Could not load saved tasks: " + ex.getMessage());
            tasks.clear();
            return false;
        } finally {
            silent = false;
        }
    }

    /**
     * A handful of everyday tasks so the first run shows something instead of
     * an empty window.
     *
     * <p>The list is chosen so that every feature has something to show: the
     * three task types, the three priorities and the three states all appear,
     * and the priority order and the due date order are deliberately
     * different, so switching the sort visibly moves the cards.</p>
     */
    private void seedDemoTasks() {
        LocalDate today = LocalDate.now();

        // Nine ordinary tasks of a student's week: every type, every status and
        // every priority appears, two of them are starred, and the due dates run
        // from one that is already late to one that is five days away, so both
        // sort orders visibly move the list.
        Task assignment = TaskFactory.create(TaskType.URGENT, "Submit the database assignment",
                "Upload the ER diagram and the SQL script before the midnight deadline.",
                TaskPriority.HIGH, today, 8);
        Task slides = TaskFactory.create(TaskType.SIMPLE, "Prepare the slides for the project demo",
                "Ten slides: one diagram per pattern, and the order we will show them in.",
                TaskPriority.HIGH, today.plusDays(1), 0);
        Task meeting = TaskFactory.create(TaskType.RECURRING, "Weekly meeting with the project group",
                "Sunday afternoon in the library: what each of us finished and what is left.",
                TaskPriority.MEDIUM, today.plusDays(1), 7);
        Task reading = TaskFactory.create(TaskType.SIMPLE, "Read chapter 6 for the algorithms quiz",
                "Graphs and shortest paths. Summarise the three algorithms on one page.",
                TaskPriority.MEDIUM, today.plusDays(3), 0);
        Task busCard = TaskFactory.create(TaskType.URGENT, "Renew the student bus card",
                "The office closes at two, so go before the lecture. Take the old card and a photo.",
                TaskPriority.HIGH, today.minusDays(1), 10);
        Task groceries = TaskFactory.create(TaskType.SIMPLE, "Buy groceries for the week",
                "Milk, eggs, bread, fruit and washing powder.",
                TaskPriority.LOW, today.plusDays(2), 0);
        Task plants = TaskFactory.create(TaskType.RECURRING, "Water the plants on the balcony",
                "The small pots dry out quickly, so this comes back every three days.",
                TaskPriority.LOW, today.plusDays(1), 3);
        Task dentist = TaskFactory.create(TaskType.SIMPLE, "Book a dentist appointment",
                "Call the clinic and ask for a morning slot next week.",
                TaskPriority.MEDIUM, today.plusDays(5), 0);
        Task labReport = TaskFactory.create(TaskType.SIMPLE, "Print the lab report for Thursday",
                "The printer in the library takes the student card.",
                TaskPriority.MEDIUM, today, 0);

        // The statuses are set on the task itself, never by editing the list,
        // so the seed goes through exactly the same door as the rest of the
        // program.
        assignment.setStatus(TaskStatus.IN_PROGRESS);
        labReport.setStatus(TaskStatus.IN_PROGRESS);
        groceries.setStatus(TaskStatus.COMPLETED);
        plants.setStatus(TaskStatus.COMPLETED);
        dentist.setStatus(TaskStatus.COMPLETED);

        slides.setStarred(true);
        assignment.setStarred(true);

        tasks.add(assignment);
        tasks.add(slides);
        tasks.add(meeting);
        tasks.add(reading);
        tasks.add(busCard);
        tasks.add(groceries);
        tasks.add(plants);
        tasks.add(dentist);
        tasks.add(labReport);
    }
}
