package todolist.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import todolist.core.TaskEvent;
import todolist.core.ToDoManager;
import todolist.core.TaskObserver;
import todolist.model.Task;
import todolist.model.TaskStatus;

/**
 * Page 3 of the four: everything about one task, on its own page.
 *
 * <p>The list shows a summary of a task; this page shows the whole of it - its
 * type, its priority, its due date, its status, the value that belongs to its
 * type (hours for an urgent task, the interval for a recurring one), its notes
 * and the day it was created - and it carries the four actions that concern
 * that one task: change its status, edit it, delete it, and go back to the
 * list.</p>
 *
 * <p>The page is an {@link TaskObserver} like the list is. When a change
 * reaches the task it is showing, it redraws itself from the manager's copy
 * instead of updating its own labels by hand, so a status changed here, on the
 * list, or by a recurring task's next occurrence always looks the same. The
 * status button does not set a status directly either: it asks
 * {@link ToDoManager#advanceStatus(Task)}, and the task's current status
 * decides what comes next.</p>
 *
 * <p>Going back does not lose anything: the list page is a separate card that
 * was never thrown away, so its filter, its sort order and its scroll position
 * are exactly as the user left them.</p>
 *
 * @author To-Do List team
 */
public class TaskDetailsPage extends JPanel implements TaskObserver {

    private final MainFrame frame;
    private final ToDoManager manager = ToDoManager.getInstance();

    private final JPanel body = new JPanel(new BorderLayout(18, 0));
    private final JScrollPane scroll;
    private final JLabel pageTitle = Theme.title("Task details", 22, Theme.TEXT);

    private Task task;

    /**
     * @param frame the window this page belongs to, used for navigation
     */
    public TaskDetailsPage(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;
        setOpaque(false);

        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 28, 18, 28));

        scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setUI(new Theme.FlatScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setOpaque(false);

        add(buildHeader(), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        manager.addObserver(this);
        render();
    }

    /** Shows the given task. Called by the window before the page comes up. */
    public void showTask(Task task) {
        this.task = task;
        render();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    /** Called by the window every time this page comes on screen. */
    public void pageShown() {
        render();
    }

    // ==================================================================
    // Header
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
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = Theme.label("Everything about one task", 10, Theme.FAINT, false);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);
        left.add(titles);
        header.add(left, BorderLayout.WEST);

        Theme.Button back = new Theme.Button("Back to list", Theme.Button.Variant.SECONDARY);
        back.setFont(Theme.bold(12));
        back.addActionListener(e -> frame.showListPage());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        right.setOpaque(false);
        right.add(back);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ==================================================================
    // Observer
    // ==================================================================

    /** Called by the ToDoManager (Observer pattern) whenever tasks change. */
    @Override
    public void onTasksChanged(TaskEvent event) {
        Task changed = event.getTask();
        if (task == null || changed == null || changed != task) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            if (event.getKind() == TaskEvent.Kind.DELETED) {
                // The task this page is about no longer exists.
                frame.showListPage();
            } else {
                render();
            }
        });
    }

    // ==================================================================
    // Layout
    // ==================================================================

    /** Rebuilds the whole page from the task the manager holds. */
    private void render() {
        body.removeAll();
        if (task == null) {
            pageTitle.setText("Task details");
            Theme.Card empty = new Theme.Card(new BorderLayout());
            empty.setBorder(new EmptyBorder(44, 24, 44, 24));
            JLabel message = Theme.title("No task is open", 17, Theme.TEXT);
            message.setHorizontalAlignment(JLabel.CENTER);
            empty.add(message, BorderLayout.CENTER);
            body.add(empty, BorderLayout.NORTH);
        } else {
            pageTitle.setText("Task details");
            body.add(buildMainColumn(), BorderLayout.CENTER);
            body.add(buildSideColumn(), BorderLayout.EAST);
        }
        body.revalidate();
        body.repaint();
    }

    /** The title of the task, its notes and what its status means. */
    private JComponent buildMainColumn() {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(buildTitleCard());
        column.add(Box.createVerticalStrut(14));
        column.add(buildNotesCard());
        column.add(Box.createVerticalStrut(14));
        column.add(buildStateCard());
        column.add(Box.createVerticalGlue());
        return column;
    }

    /** The done box, the title of the task and its badges. */
    private JComponent buildTitleCard() {
        final Color accent = accentColor();
        // The card paints the same coloured ribbon as the card in the list, so the
        // urgency of the task is the first thing the page says.
        Theme.Card card = new Theme.Card(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                // The same band on the left edge as the card in the list, and the
                // same quiet wash once the task is done, so the two pages read as
                // one product.
                java.awt.Shape rounded = new java.awt.geom.RoundRectangle2D.Float(
                        1, 1, getWidth() - 3, getHeight() - 4, 18, 18);
                java.awt.Shape previousClip = g2.getClip();
                if (task.isCompleted()) {
                    g2.clip(rounded);
                    g2.setColor(tintColor());
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setClip(previousClip);
                }

                g2.setColor(accent);
                g2.fillRoundRect(1, 16, 4, getHeight() - 34, 4, 4);
                g2.dispose();
            }
        };
        card.setBorder(new EmptyBorder(20, 28, 20, 24));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        JPanel titleRow = new JPanel(new BorderLayout(14, 0));
        titleRow.setOpaque(false);

        Theme.Check done = new Theme.Check(task.isCompleted());
        done.setToolTipText(task.isCompleted()
                ? "Untick to reopen the task" : "Tick to mark the task as completed");
        done.addActionListener(e -> manager.setCompleted(task, done.isChecked()));
        JPanel checkHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
        checkHolder.setOpaque(false);
        checkHolder.add(done);
        titleRow.add(checkHolder, BorderLayout.WEST);

        // The title wraps instead of running off the card, which is what keeps a
        // long title - and a right-to-left Arabic one - inside the page.
        String shown = escape(task.getTitle());
        if (task.isCompleted()) {
            shown = "<strike>" + shown + "</strike>";
        }
        JLabel title = new JLabel("<html><div style='width:420px'>" + shown + "</div></html>");
        title.setFont(Theme.display(Font.BOLD, 26));
        title.setForeground(task.isCompleted() ? Theme.FAINT : Theme.TEXT);
        titleRow.add(title, BorderLayout.CENTER);

        Theme.PillButton statusPill = new Theme.PillButton(
                task.getStatus().getLabel(),
                task.getStatus().getTextColor(),
                task.getStatus().getSoftColor());
        statusPill.setToolTipText("Move this task to its next status");
        statusPill.addActionListener(e -> manager.advanceStatus(task));
        JPanel pillHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        pillHolder.setOpaque(false);
        pillHolder.add(statusPill);
        titleRow.add(pillHolder, BorderLayout.EAST);
        card.add(titleRow, BorderLayout.NORTH);

        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        meta.setOpaque(false);
        JPanel dotHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        dotHolder.setOpaque(false);
        dotHolder.setBorder(new EmptyBorder(5, 0, 0, 0));
        dotHolder.add(TaskCard.dot(accent));
        meta.add(dotHolder);
        meta.add(new Theme.Pill(task.getType().getLabel(), accent, Theme.soft(accent)));
        meta.add(new Theme.Pill(task.getPriority().getLabel(), task.getPriority().getColor(),
                Theme.soft(task.getPriority().getColor())));
        if (task.isOverdue()) {
            meta.add(new Theme.Pill("Overdue", Theme.DANGER, Theme.DANGER_SOFT));
        }
        if (task.isStarred()) {
            meta.add(new Theme.Pill("Important", Theme.PRIMARY, Theme.PRIMARY_SOFT));
        }

        JLabel due = Theme.label(task.getDueLabel(), 12, dueColor(), true);
        due.setBorder(new EmptyBorder(0, 4, 0, 0));
        meta.add(due);
        card.add(meta, BorderLayout.SOUTH);
        return card;
    }

    /** The notes of the task, in the words the user wrote them in. */
    private JComponent buildNotesCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 24, 20, 24));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1000));

        card.add(sectionCaption("Notes"), BorderLayout.NORTH);

        String notes = task.getDescription() == null ? "" : task.getDescription().trim();
        JLabel text;
        if (notes.isEmpty()) {
            text = Theme.label("No notes were added to this task.", 12.5f, Theme.FAINT, false);
        } else {
            text = new JLabel("<html><div style='width:470px'>" + escape(notes) + "</div></html>");
            text.setFont(Theme.regular(12.5f));
            text.setForeground(Theme.MUTED);
        }
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    /** What the current status means, in the words of that status. */
    private JComponent buildStateCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 24, 18, 24));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        card.add(sectionCaption("What this status means"), BorderLayout.NORTH);
        JLabel hint = new JLabel("<html><div style='width:470px'>" + escape(task.getStatusHint())
                + "</div></html>");
        hint.setFont(Theme.regular(12.5f));
        hint.setForeground(Theme.MUTED);
        card.add(hint, BorderLayout.CENTER);
        return card;
    }

    /** The facts of the task, and the four things the user can do with it. */
    private JComponent buildSideColumn() {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setPreferredSize(new Dimension(348, 0));

        Theme.Card facts = new Theme.Card(new BorderLayout(0, 12));
        facts.setBorder(new EmptyBorder(18, 22, 18, 22));
        facts.setAlignmentX(Component.LEFT_ALIGNMENT);
        facts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1000));
        facts.add(sectionCaption("The details"), BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.add(infoRow("Type", Theme.label(task.getType().getLabel(), 12, Theme.TEXT, true)));
        rows.add(divider());
        rows.add(infoRow("Priority", new Theme.Pill(task.getPriority().getLabel(),
                task.getPriority().getColor(), Theme.soft(task.getPriority().getColor()))));
        rows.add(divider());
        rows.add(infoRow("Status", new Theme.Pill(task.getStatus().getLabel(),
                task.getStatus().getTextColor(), task.getStatus().getSoftColor())));
        rows.add(divider());
        rows.add(infoRow("Due date", Theme.label(dueText(), 12, dueColor(), true)));
        rows.add(divider());
        rows.add(infoRow(extraCaption(), Theme.label(extraText(), 12, Theme.TEXT, true)));
        rows.add(divider());
        rows.add(infoRow("Created", Theme.label(createdText(), 12, Theme.TEXT, true)));
        rows.add(divider());
        rows.add(infoRow("Colour", buildColourValue()));
        rows.add(divider());
        rows.add(infoRow("Important", Theme.label(task.isStarred() ? "Yes, starred" : "Not starred",
                12, task.isStarred() ? Theme.PRIMARY : Theme.MUTED, task.isStarred())));
        facts.add(rows, BorderLayout.CENTER);
        column.add(facts);
        column.add(Box.createVerticalStrut(14));

        column.add(buildActionsCard());
        column.add(Box.createVerticalGlue());
        return column;
    }

    /** Change the status, edit, delete, and the way back. */
    private JComponent buildActionsCard() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        card.add(sectionCaption("Actions"), BorderLayout.NORTH);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        Theme.Button advance = new Theme.Button(statusButtonText(), Theme.Button.Variant.PRIMARY);
        advance.setAlignmentX(Component.LEFT_ALIGNMENT);
        advance.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        advance.setToolTipText(task.getStatusHint());
        advance.addActionListener(e -> manager.advanceStatus(task));
        buttons.add(advance);
        buttons.add(Box.createVerticalStrut(8));

        Theme.Button edit = new Theme.Button("Edit this task", Theme.Button.Variant.SECONDARY);
        edit.setAlignmentX(Component.LEFT_ALIGNMENT);
        edit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        edit.addActionListener(e -> frame.showEditForm(task, MainFrame.PAGE_DETAILS));
        buttons.add(edit);
        buttons.add(Box.createVerticalStrut(8));

        Theme.Button delete = new Theme.Button("Delete this task", Theme.Button.Variant.DANGER);
        delete.setAlignmentX(Component.LEFT_ALIGNMENT);
        delete.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        delete.addActionListener(e -> {
            if (frame.confirmDelete(task)) {
                frame.showListPage();
            }
        });
        buttons.add(delete);
        buttons.add(Box.createVerticalStrut(10));

        JLabel hint = Theme.label("The status moves through three stages:", 10.5f, Theme.FAINT, false);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.add(hint);
        JLabel chain = Theme.label("Pending > In Progress > Completed", 10.5f, Theme.FAINT, false);
        chain.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.add(chain);

        card.add(buttons, BorderLayout.CENTER);
        return card;
    }

    // ==================================================================
    // Small pieces
    // ==================================================================

    /**
     * The swatch of the colour the task is drawn in, with the name of that colour.
     *
     * <p>The swatch is filled with the colour itself and has no outline, so the
     * row reads as information about the task and not as a check box the user
     * could press: this page never changes the colour of a task.</p>
     */
    private JComponent buildColourValue() {
        final Color colour = accentColor();
        JComponent swatch = new JComponent() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(colour);
                g2.fillRoundRect(0, 0, 12, 12, 4, 4);
                g2.dispose();
            }
        };
        swatch.setPreferredSize(new Dimension(12, 12));
        swatch.setMinimumSize(new Dimension(12, 12));
        swatch.setMaximumSize(new Dimension(12, 12));

        String name = task.getColour() == null ? "Automatic" : task.getColour();
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        row.setOpaque(false);
        row.add(Theme.label(name, 12, Theme.TEXT, true));
        row.add(swatch);
        return row;
    }

    /** The small caption in capitals above a block of the page. */
    private JComponent sectionCaption(String text) {
        JLabel caption = Theme.label(text.toUpperCase(Locale.ENGLISH), 9.5f, Theme.FAINT, true);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(caption);
        return row;
    }

    /** One line of the details card: a caption on the left, a value on the right. */
    private JComponent infoRow(String caption, JComponent value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        row.setBorder(new EmptyBorder(7, 0, 7, 0));
        row.add(Theme.label(caption, 11, Theme.MUTED, false), BorderLayout.WEST);

        JPanel holder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        holder.setOpaque(false);
        holder.add(value);
        row.add(holder, BorderLayout.EAST);
        return row;
    }

    /** A hairline between two lines of the details card. */
    private JComponent divider() {
        JPanel line = new JPanel();
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(1, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        return line;
    }

    /** The same urgency colour the list uses: rose, amber, green or muted grey. */
    private Color accentColor() {
        return Theme.accentFor(task.getColour(),
                task.getType() == todolist.model.TaskType.URGENT,
                task.getPriority() == todolist.model.TaskPriority.HIGH,
                task.isCompleted());
    }

    /** The pale tint of the same colour, used for the swatch of the colour row. */
    private Color tintColor() {
        return Theme.tintFor(task.getColour(),
                task.getType() == todolist.model.TaskType.URGENT,
                task.getPriority() == todolist.model.TaskPriority.HIGH,
                task.isCompleted());
    }

    private String statusButtonText() {
        TaskStatus status = task.getStatus();
        if (status == TaskStatus.PENDING) {
            return "Start work  (In Progress)";
        }
        if (status == TaskStatus.IN_PROGRESS) {
            return "Mark as Completed";
        }
        return "Reopen the task";
    }

    private String extraCaption() {
        if (task.getType() == todolist.model.TaskType.URGENT) {
            return "Finish within";
        }
        if (task.getType() == todolist.model.TaskType.RECURRING) {
            return "Repeats every";
        }
        return "Extra value";
    }

    private String extraText() {
        if (task.getType() == todolist.model.TaskType.URGENT) {
            return task.getExtraValue() + " hours";
        }
        if (task.getType() == todolist.model.TaskType.RECURRING) {
            int days = task.getExtraValue();
            return days + (days == 1 ? " day" : " days");
        }
        return "Nothing extra";
    }

    private String dueText() {
        LocalDate due = task.getDueDate();
        if (due == null) {
            return "No due date";
        }
        return due.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH));
    }

    private String createdText() {
        LocalDate created = task.getCreatedDate();
        if (created == null) {
            return "Not recorded";
        }
        return created.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH));
    }

    /** Rose when the deadline has passed, amber when it is today. */
    private java.awt.Color dueColor() {
        if (task.isOverdue()) {
            return Theme.DANGER;
        }
        if (task.getDaysUntilDue() == 0 && !task.isCompleted()) {
            return new java.awt.Color(0xA0, 0x6E, 0x1E);
        }
        return Theme.MUTED;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
