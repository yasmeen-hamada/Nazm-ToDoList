package todolist;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import todolist.core.NotificationService;
import todolist.core.ToDoManager;
import todolist.ui.MainFrame;

/**
 * PROGRAM ENTRY POINT.
 *
 * <p>Two things happen before the first window appears:</p>
 * <ol>
 *   <li>The two Singletons are created: {@link ToDoManager} (the task list) and
 *       {@link NotificationService} (the message strip). The manager is told
 *       that the notification service is one of its observers, so every change
 *       automatically produces a message. The main window registers itself as
 *       an observer in its own constructor.</li>
 *   <li>Everything that touches Swing runs on the Event Dispatch Thread, which
 *       is the thread Swing is designed for. {@code invokeLater} hands the work
 *       to it.</li>
 * </ol>
 *
 * <p>The window that opens first is the {@link MainFrame}, and it opens on the
 * opening page. All five pages of the program - the opening page, the list, the
 * page of one task, the form and the profile page - live inside that one
 * window.</p>
 *
 * @author To-Do List team
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Any look and feel is fine: the application paints its own widgets.
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ToDoManager.getInstance().addObserver(NotificationService.getInstance());
                MainFrame window = new MainFrame();
                window.setVisible(true);
            }
        });
    }
}
