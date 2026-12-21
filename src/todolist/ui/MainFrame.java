package todolist.ui;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import todolist.core.ToDoManager;
import todolist.model.Task;

/**
 * The main window, and the five pages it holds.
 *
 * <p>The program is a five-page application: the opening page, the list, the
 * page of one task, the form and the profile page. All five live in the same
 * window, inside a
 * {@link CardLayout}, so moving from one to another never opens a second window
 * and never loses what the page behind already knows - the filter, the sort
 * order and the scroll position of the list are still there when the user comes
 * back to it.</p>
 *
 * <p>This class owns the navigation only. Each page builds its own controls and
 * talks to {@link ToDoManager}; the frame decides which page is on screen and
 * keeps the one piece of state that belongs to the window as a whole: which
 * page the form should return to when it closes.</p>
 *
 * @author To-Do List team
 */
public class MainFrame extends JFrame {

    /** Card name of the opening page. */
    public static final String PAGE_OPENING = "opening";
    /** Card name of the task list. */
    public static final String PAGE_LIST = "list";
    /** Card name of the page that shows one task. */
    public static final String PAGE_DETAILS = "details";
    /** Card name of the new / edit form. */
    public static final String PAGE_FORM = "form";
    /** Card name of the profile page. */
    public static final String PAGE_PROFILE = "profile";

    private final ToDoManager manager = ToDoManager.getInstance();

    private final CardLayout cards = new CardLayout();
    private final JPanel pageHost = new Theme.GradientPanel(cards);

    private final OpeningPage openingPage;
    private final ListPage listPage;
    private final TaskDetailsPage detailsPage;
    private final TaskFormPage formPage;
    private final ProfilePage profilePage;

    /** The page the form returns to: the list, or the task page it was opened from. */
    private String formReturnPage = PAGE_LIST;

    /** Builds the window and shows the opening page. */
    public MainFrame() {
        super("Nazm - To-Do List Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 640));
        setSize(1180, 780);
        setLocationRelativeTo(null);

        openingPage = new OpeningPage(this);
        listPage = new ListPage(this);
        detailsPage = new TaskDetailsPage(this);
        formPage = new TaskFormPage(this);
        profilePage = new ProfilePage(this);

        pageHost.add(openingPage, PAGE_OPENING);
        pageHost.add(listPage, PAGE_LIST);
        pageHost.add(detailsPage, PAGE_DETAILS);
        pageHost.add(formPage, PAGE_FORM);
        pageHost.add(profilePage, PAGE_PROFILE);
        setContentPane(pageHost);

        showPage(PAGE_OPENING);
    }

    // ==================================================================
    // Navigation between the five pages
    // ==================================================================

    /**
     * Puts one of the five pages on screen.
     *
     * @param page one of the {@code PAGE_} constants of this class
     */
    public void showPage(String page) {
        cards.show(pageHost, page);
        // The Enter key belongs to the page the user is looking at.
        getRootPane().setDefaultButton(null);
        if (PAGE_OPENING.equals(page)) {
            openingPage.pageShown();
        } else if (PAGE_LIST.equals(page)) {
            listPage.pageShown();
        } else if (PAGE_DETAILS.equals(page)) {
            detailsPage.pageShown();
        } else if (PAGE_FORM.equals(page)) {
            formPage.pageShown();
        } else if (PAGE_PROFILE.equals(page)) {
            profilePage.pageShown();
        }
        pageHost.revalidate();
        pageHost.repaint();
    }

    /** The avatar in the header: from the list to the profile page. */
    public void showProfilePage() {
        showPage(PAGE_PROFILE);
    }

    /**
     * The Start button of the opening page: it saves the name the user typed, if
     * she typed one, and then shows the list.
     *
     * @param name the name to call the user by, or an empty string
     */
    public void start(String name) {
        saveUserName(name);
        showListPage();
    }

    /**
     * Saves the name and keeps the header of the list in step with it.
     *
     * @param name the name to call the user by, or an empty string
     */
    public void saveUserName(String name) {
        manager.setUserName(name);
        listPage.refreshUserName();
    }

    /** The Start button: from the opening page to the list. */
    public void showListPage() {
        showPage(PAGE_LIST);
    }

    /**
     * The Log out control on the list: back to the opening page.
     *
     * <p>Logging out is a move between pages and nothing more. The tasks stay in
     * the manager and in the saved file, so signing back in - with the name still
     * in the field - lands on the list exactly as it was left.</p>
     */
    public void logout() {
        showPage(PAGE_OPENING);
    }

    /** A card, a table row or the Edit button: open one task on its own page. */
    public void showDetailsPage(Task task) {
        detailsPage.showTask(task);
        showPage(PAGE_DETAILS);
    }

    /** The New task button: an empty form that returns to the list. */
    public void showNewTaskForm() {
        formReturnPage = PAGE_LIST;
        formPage.begin(null, PAGE_LIST);
        showPage(PAGE_FORM);
    }

    /**
     * The Edit button, on the list or on the task page.
     *
     * @param task       the task to edit
     * @param returnPage the page to go back to when the form closes
     */
    public void showEditForm(Task task, String returnPage) {
        formReturnPage = returnPage;
        formPage.begin(task, returnPage);
        showPage(PAGE_FORM);
    }

    /** Cancel on the form, or a saved task: back to the page the form came from. */
    public void closeForm() {
        showPage(formReturnPage);
    }

    /**
     * Called by the form when the user presses Save. The form has already built
     * the task through the factory; the window decides whether it is new.
     *
     * @param original the task that was edited, or {@code null} for a new one
     * @param result   the finished task
     */
    public void submitForm(Task original, Task result) {
        if (result == null) {
            return;
        }
        if (original == null) {
            manager.addTask(result);
        } else {
            manager.updateTask(result);
        }
        closeForm();
    }

    // ==================================================================
    // Shared actions
    // ==================================================================

    /**
     * Asks the one confirmation question of the program and deletes the task if
     * the answer is yes. Both the card and the task page use it, so the question
     * is written in one place.
     *
     * @param task the task to delete
     * @return true when the task was deleted
     */
    public boolean confirmDelete(Task task) {
        if (task == null) {
            return false;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete \"" + task.getTitle() + "\"?", "Delete task",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return false;
        }
        manager.deleteTask(task);
        return true;
    }
}
