package todolist.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import todolist.core.ToDoManager;
import todolist.model.Task;

/**
 * Page 5 of the five: the profile page.
 *
 * <p>The page is deliberately light. There is no account behind it, no password
 * and no user store: it holds the name the user asked the program to call her
 * by, the day her list was started, and four plain numbers about the list. The
 * name can be changed here, and the same name is what the header of the list
 * page shows in its small round avatar.</p>
 *
 * <p>Like the other pages it is a pure view: it asks {@link ToDoManager} for the
 * tasks and for the name, and it tells the window when the name changes, so the
 * header and the opening page stay in step.</p>
 *
 * @author To-Do List team
 */
public class ProfilePage extends JPanel {

    private static final DateTimeFormatter DAY =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private final MainFrame frame;
    private final ToDoManager manager = ToDoManager.getInstance();

    private final Theme.Avatar avatar = new Theme.Avatar(76);
    private final JLabel nameLabel = Theme.title("Hello", 26, Theme.TEXT);
    private final JLabel startedLabel = Theme.label("", 11.5f, Theme.FAINT, false);
    private final Theme.Field nameField = new Theme.Field("Your name");
    private final Theme.Button saveButton = new Theme.Button("Save", Theme.Button.Variant.PRIMARY);

    private final JLabel totalValue = Theme.title("0", 30, Theme.TEXT);
    private final JLabel doneValue = Theme.title("0", 30, Theme.TEXT);
    private final JLabel openValue = Theme.title("0", 30, Theme.TEXT);
    private final JLabel starredValue = Theme.title("0", 30, Theme.TEXT);

    /**
     * @param frame the window this page belongs to, used by the Back button
     */
    public ProfilePage(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;
        setOpaque(false);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    /** Called by the window every time this page comes on screen. */
    public void pageShown() {
        render();
        getRootPane().setDefaultButton(saveButton);
    }

    // ==================================================================
    // Layout
    // ==================================================================

    private JComponent buildHeader() {
        JPanel header = new Theme.AppBar(new BorderLayout());
        header.setBorder(new EmptyBorder(14, 28, 14, 28));

        // The lockup is the identity of the program, so it opens the bar of every
        // page; the name of the page stands beside it.
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        left.add(Theme.Lockup.header());
        left.add(Box.createHorizontalStrut(16));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = Theme.title("Your profile", 24, Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = Theme.label("Your name, and your list at a glance", 10, Theme.FAINT, false);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);
        left.add(titles);
        header.add(left, BorderLayout.WEST);

        Theme.Button back = new Theme.Button("Back to list", Theme.Button.Variant.SECONDARY);
        back.addActionListener(e -> frame.showListPage());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        right.setOpaque(false);
        right.add(back);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JComponent buildBody() {
        Theme.GradientPanel background = new Theme.GradientPanel(new BorderLayout());
        background.setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(buildIdentityCard());
        column.add(Box.createVerticalStrut(14));
        column.add(buildNumbersRow());
        column.add(Box.createVerticalStrut(16));

        JLabel note = Theme.label(
                "Your tasks are saved on this computer in a plain text file, and the name is only a "
                + "label on the window. There is no password to remember.",
                11.5f, Theme.FAINT, false);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        column.add(note);
        column.add(Box.createVerticalGlue());
        background.add(column, BorderLayout.CENTER);
        return background;
    }

    /** The avatar, the name and the field that changes it. */
    private JComponent buildIdentityCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(22, 26, 20, 26));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        JPanel identity = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        identity.setOpaque(false);
        identity.add(avatar);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        startedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        texts.add(Box.createVerticalStrut(10));
        texts.add(nameLabel);
        texts.add(Box.createVerticalStrut(6));
        texts.add(startedLabel);
        identity.add(texts);
        card.add(identity, BorderLayout.NORTH);

        JPanel change = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        change.setOpaque(false);
        JLabel caption = Theme.label("Change your name", 11, Theme.MUTED, false);
        change.add(caption);
        nameField.setPreferredSize(new Dimension(240, 38));
        change.add(nameField);
        saveButton.setPreferredSize(new Dimension(96, 38));
        saveButton.addActionListener(e -> {
            frame.saveUserName(nameField.getText());
            render();
        });
        change.add(saveButton);
        card.add(change, BorderLayout.CENTER);
        return card;
    }

    /** Four plain numbers about the list, in the same cards as the rest of the program. */
    private JComponent buildNumbersRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        row.add(numberCard("Tasks in total", totalValue));
        row.add(numberCard("Completed", doneValue));
        row.add(numberCard("Still open", openValue));
        row.add(numberCard("Starred", starredValue));
        return row;
    }

    private JComponent numberCard(String caption, JLabel value) {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.add(Theme.label(caption.toUpperCase(Locale.ENGLISH), 9.5f, Theme.FAINT, true),
                BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    // ==================================================================
    // Data
    // ==================================================================

    /** Reads the name and the numbers again and paints them. */
    private void render() {
        String name = manager.getUserName();
        avatar.setName(name);
        nameLabel.setText(name.isEmpty() ? "Hello" : "Hello, " + name);
        nameField.setText(name);
        startedLabel.setText("Your list was started on "
                + manager.getStartedOn().format(DAY)
                + (name.isEmpty() ? ". Add your name and the header will greet you." : "."));

        List<Task> all = manager.getTasks(null, "", null);
        int done = 0;
        int open = 0;
        int starred = 0;
        for (Task task : all) {
            if (task.isCompleted()) {
                done++;
            } else {
                open++;
            }
            if (task.isStarred()) {
                starred++;
            }
        }
        totalValue.setText(String.valueOf(all.size()));
        doneValue.setText(String.valueOf(done));
        openValue.setText(String.valueOf(open));
        starredValue.setText(String.valueOf(starred));
    }
}
