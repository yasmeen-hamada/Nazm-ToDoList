package todolist.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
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
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import todolist.core.NotificationService;
import todolist.core.TaskEvent;
import todolist.core.ToDoManager;
import todolist.core.TaskObserver;
import todolist.model.Task;
import todolist.model.TaskStatus;

/**
 * Page 2 of the five: the task list.
 *
 * <p>It holds the counters, the search / filter / sort bar, the list of task
 * cards, the same tasks as a table, and the message strip. The page is an
 * {@link TaskObserver}, so it never refreshes itself by hand after a change:
 * the {@link ToDoManager} tells it that something changed and it redraws. That
 * is the Observer pattern doing real work in the application.</p>
 *
 * <p>Because the page is a card inside the window instead of a window of its
 * own, everything the user set up stays exactly as it was while they open a
 * task and come back: the filter chip, the sort chip, the search text and the
 * scroll position are fields of this page, and the page is never rebuilt.</p>
 *
 * @author To-Do List team
 */
public class ListPage extends JPanel implements TaskObserver {

    private final MainFrame frame;
    private final ToDoManager manager = ToDoManager.getInstance();
    private final NotificationService notifications = NotificationService.getInstance();

    private final Theme.Field searchField = new Theme.Field("Search tasks...");
    private final Theme.Chip[] filterChips = {
            new Theme.Chip("All"), new Theme.Chip("Pending"),
            new Theme.Chip("In progress"), new Theme.Chip("Completed"), new Theme.Chip("Starred")};
    private final Theme.Chip[] sortChips = {new Theme.Chip("Priority"), new Theme.Chip("Due date")};
    private final Theme.Chip[] viewChips = {new Theme.Chip("List"), new Theme.Chip("Table")};

    private final JPanel listPanel = new JPanel();
    private final JPanel viewHolder = new JPanel();
    private final JPanel emptyHolder = new JPanel(new BorderLayout());
    private JScrollPane listScroll;
    private TaskTable table;
    private final JLabel[] counterValues = new JLabel[4];
    private final JLabel footerLeft = new JLabel(" ");
    private final JLabel toastLabel = new JLabel(" ");
    private final Theme.Card toastCard = new Theme.Card(new BorderLayout(8, 0));
    private final ProgressBar progressBar = new ProgressBar();
    private final JLabel progressLabel = new JLabel("0%");

    private Theme.Button newTaskButton;
    private Theme.Button clearCompletedButton;
    private Timer toastTimer;

    /** What a card does when the user clicks one of its controls. */
    private final TaskCard.Actions cardActions = new TaskCard.Actions() {
        @Override
        public void onOpen(Task task) {
            frame.showDetailsPage(task);
        }

        @Override
        public void onAdvance(Task task) {
            manager.advanceStatus(task);
        }

        @Override
        public void onToggleDone(Task task) {
            manager.setCompleted(task, !task.isCompleted());
        }

        @Override
        public void onEdit(Task task) {
            frame.showEditForm(task, MainFrame.PAGE_LIST);
        }

        @Override
        public void onDelete(Task task) {
            frame.confirmDelete(task);
        }

        @Override
        public void onStar(Task task) {
            manager.toggleStar(task);
        }
    };

    /**
     * @param frame the window this page belongs to, used for navigation
     */
    public ListPage(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;
        setOpaque(false);

        add(buildBackground(), BorderLayout.CENTER);

        // Every control that filters or sorts the list must refresh it.
        for (int i = 0; i < viewChips.length; i++) {
            final int index = i;
            viewChips[i].addActionListener(e -> {
                selectView(index);
                refresh();
            });
        }
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
        for (int i = 0; i < filterChips.length; i++) {
            final int index = i;
            filterChips[i].addActionListener(e -> {
                selectFilter(index);
                refresh();
            });
        }
        for (int i = 0; i < sortChips.length; i++) {
            final int index = i;
            sortChips[i].addActionListener(e -> {
                selectSort(index);
                refresh();
            });
        }
        selectFilter(0);
        selectSort(0);
        selectView(0);

        manager.addObserver(this);
        notifications.addListener(this::showToast);

        refresh();
    }

    /** Called by the window every time this page comes back on screen. */
    public void pageShown() {
        getRootPane().setDefaultButton(newTaskButton);
        revalidate();
        repaint();
    }

    // ==================================================================
    // Layout
    // ==================================================================

    private JComponent buildBackground() {
        JPanel root = new Theme.GradientPanel(new BorderLayout());
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
        return root;
    }

    private final Theme.Avatar headerAvatar = new Theme.Avatar(32);
    private final JLabel headerName = Theme.label("", 11.5f, Theme.TEXT, true);

    /**
     * Paints the name the user gave into the header. Called by the window
     * whenever the name changes, so the header and the profile page agree.
     */
    public void refreshUserName() {
        String name = todolist.core.ToDoManager.getInstance().getUserName();
        headerAvatar.setName(name);
        headerName.setText(name.isEmpty() ? "Hello" : name);
        headerName.setForeground(name.isEmpty() ? Theme.MUTED : Theme.TEXT);
        headerAvatar.repaint();
        headerName.repaint();
    }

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
        JLabel title = Theme.title("To-Do List", 24, Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        left.add(titles);
        header.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 14));
        right.setOpaque(false);
        for (Theme.Chip chip : viewChips) {
            right.add(chip);
        }
        JLabel today = Theme.label(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)),
                11, Theme.FAINT, false);
        right.add(today);

        // Refresh reads the saved list again and redraws the page the user is
        // on; it is the one control that puts the screen back in step with the
        // file without changing anything.
        Theme.Button refreshButton = new Theme.Button("Refresh", Theme.Button.Variant.GHOST);
        refreshButton.setFont(Theme.bold(11));
        refreshButton.setToolTipText("Read the saved list again and redraw this page");
        refreshButton.addActionListener(e -> {
            manager.reload();
            refresh();
        });
        right.add(refreshButton);

        // The avatar and the name are the way into the profile page. They are the
        // only part of the header that opens something, so they carry the hand
        // cursor and a tooltip.
        JPanel profile = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        profile.setOpaque(false);
        profile.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        profile.setToolTipText("Open your profile");
        profile.add(headerAvatar);
        profile.add(headerName);
        profile.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                frame.showProfilePage();
            }
        });
        right.add(profile);

        // Log out sits beside the name, where the user looks for it: it goes back
        // to the opening page and leaves the tasks exactly as they are.
        Theme.Button logout = new Theme.Button("Log out", Theme.Button.Variant.GHOST);
        logout.setFont(Theme.bold(11));
        logout.setToolTipText("Back to the opening page");
        logout.addActionListener(e -> frame.logout());
        right.add(logout);

        header.add(right, BorderLayout.EAST);
        refreshUserName();
        return header;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(20, 28, 4, 28));

        body.add(buildCounters());
        body.add(Box.createVerticalStrut(16));
        body.add(buildToolbar());
        body.add(Box.createVerticalStrut(14));
        body.add(buildList());
        return body;
    }

    /** One wide card holding the four counters and the progress bar. */
    private JComponent buildCounters() {
        Theme.Card card = new Theme.Card(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 6, 12, 6));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

        JPanel row = new JPanel(new GridLayout(1, 4));
        row.setOpaque(false);
        row.add(counterColumn("All tasks", Theme.PRIMARY, 0, false));
        row.add(counterColumn("Pending", TaskStatus.PENDING.getTextColor(), 1, true));
        row.add(counterColumn("In progress", TaskStatus.IN_PROGRESS.getTextColor(), 2, true));
        row.add(counterColumn("Completed", TaskStatus.COMPLETED.getTextColor(), 3, true));
        card.add(row, BorderLayout.CENTER);

        JPanel progressRow = new JPanel(new BorderLayout(12, 0));
        progressRow.setOpaque(false);
        progressRow.setBorder(new EmptyBorder(12, 22, 2, 22));
        progressBar.setPreferredSize(new Dimension(100, 6));
        progressRow.add(Theme.label("Overall progress", 10.5f, Theme.MUTED, false), BorderLayout.WEST);
        progressRow.add(progressBar, BorderLayout.CENTER);
        progressLabel.setFont(Theme.bold(11));
        progressLabel.setForeground(Theme.PRIMARY);
        progressLabel.setHorizontalAlignment(JLabel.RIGHT);
        progressLabel.setPreferredSize(new Dimension(44, 16));
        progressRow.add(progressLabel, BorderLayout.EAST);
        card.add(progressRow, BorderLayout.SOUTH);
        return card;
    }

    private JComponent counterColumn(String caption, Color color, int index, boolean withDivider) {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        if (withDivider) {
            column.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER),
                    new EmptyBorder(0, 22, 0, 8)));
        } else {
            column.setBorder(new EmptyBorder(0, 22, 0, 8));
        }

        JLabel value = Theme.title("0", 30, Theme.TEXT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        counterValues[index] = value;

        JPanel captionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        captionRow.setOpaque(false);
        captionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        captionRow.add(Theme.dot(color));
        captionRow.add(Theme.label(caption, 11, Theme.MUTED, false));

        column.add(value);
        column.add(Box.createVerticalStrut(2));
        column.add(captionRow);
        return column;
    }

    private JComponent buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(14, 0));
        bar.setOpaque(false);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        searchField.setPreferredSize(new Dimension(266, 40));
        searchField.setSearchIcon(true);
        left.add(searchField);
        for (Theme.Chip chip : filterChips) {
            left.add(chip);
        }
        bar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(Theme.label("Sort by", 11, Theme.MUTED, false));
        for (Theme.Chip chip : sortChips) {
            right.add(chip);
        }
        newTaskButton = new Theme.Button("+  New task", Theme.Button.Variant.PRIMARY);
        newTaskButton.addActionListener(e -> frame.showNewTaskForm());
        JPanel buttonHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonHolder.setOpaque(false);
        buttonHolder.add(newTaskButton);
        right.add(buttonHolder);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildList() {
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(new EmptyBorder(2, 2, 10, 8));

        listScroll = new JScrollPane(listPanel);
        listScroll.setBorder(BorderFactory.createEmptyBorder());
        listScroll.setOpaque(false);
        listScroll.getViewport().setOpaque(false);
        listScroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        listScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        listScroll.getVerticalScrollBar().setUnitIncrement(18);
        listScroll.getVerticalScrollBar().setUI(new Theme.FlatScrollBarUI());
        listScroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        listScroll.getVerticalScrollBar().setOpaque(false);
        listScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        listScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        table = new TaskTable(cardActions);

        emptyHolder.setOpaque(false);
        emptyHolder.setAlignmentX(Component.LEFT_ALIGNMENT);

        viewHolder.setOpaque(false);
        viewHolder.setLayout(new CardLayout());
        viewHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        viewHolder.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        viewHolder.add(listScroll, "list");
        viewHolder.add(table, "table");
        viewHolder.add(emptyHolder, "empty");
        return viewHolder;
    }

    private JComponent buildFooter() {
        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(4, 28, 12, 28));

        toastCard.setBorder(new EmptyBorder(10, 16, 10, 16));
        toastCard.setFill(Theme.PRIMARY_SOFT);
        toastCard.setShadow(false);
        toastLabel.setFont(Theme.regular(12));
        toastLabel.setForeground(Theme.PRIMARY);
        toastCard.add(toastLabel, BorderLayout.CENTER);
        toastCard.setVisible(false);

        JPanel toastRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        toastRow.setOpaque(false);
        toastRow.add(toastCard);
        south.add(toastRow, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        footerLeft.setFont(Theme.regular(11));
        footerLeft.setForeground(Theme.FAINT);
        bottom.add(footerLeft, BorderLayout.WEST);

        clearCompletedButton = new Theme.Button("Clear completed", Theme.Button.Variant.GHOST);
        clearCompletedButton.setFont(Theme.bold(11));
        clearCompletedButton.setBorder(new EmptyBorder(4, 10, 4, 10));
        clearCompletedButton.addActionListener(e -> manager.clearCompleted());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(clearCompletedButton);
        bottom.add(right, BorderLayout.EAST);
        south.add(bottom, BorderLayout.CENTER);
        return south;
    }

    // ==================================================================
    // Refreshing the view
    // ==================================================================

    /** Called by the ToDoManager (Observer pattern) whenever tasks change. */
    @Override
    public void onTasksChanged(TaskEvent event) {
        SwingUtilities.invokeLater(this::refresh);
    }

    /** Rebuilds the cards and the counters from the current task list. */
    private void refresh() {
        // The cards are rebuilt from scratch, so the position of the scroll bar
        // is remembered first and put back afterwards. Without this the list
        // would jump to the top every time a status changed.
        final int scrollPosition = listScroll == null ? 0 : listScroll.getVerticalScrollBar().getValue();

        updateCounters(manager.getTasks(null, "", null));

        List<Task> tasks = manager.getTasks(selectedStatus(), searchField.getText(), selectedSortOrder());
        if (starredOnly()) {
            tasks = starred(tasks);
        }

        listPanel.removeAll();
        if (!tasks.isEmpty() && !tableMode()) {
            for (Task task : tasks) {
                listPanel.add(new TaskCard(task, cardActions));
                listPanel.add(Box.createVerticalStrut(10));
            }
        }
        listPanel.add(Box.createVerticalGlue());
        listPanel.revalidate();
        listPanel.repaint();

        table.setTasks(tasks);

        emptyHolder.removeAll();
        emptyHolder.add(buildEmptyState(), BorderLayout.NORTH);
        emptyHolder.revalidate();
        emptyHolder.repaint();

        // Both views are fed the same list, so only the shape of it changes.
        CardLayout views = (CardLayout) viewHolder.getLayout();
        if (tasks.isEmpty()) {
            views.show(viewHolder, "empty");
        } else if (tableMode()) {
            views.show(viewHolder, "table");
        } else {
            views.show(viewHolder, "list");
        }

        SwingUtilities.invokeLater(() -> {
            if (listScroll != null) {
                listScroll.getVerticalScrollBar().setValue(scrollPosition);
            }
        });
    }

    /** Fills the four counters, the progress bar and the footer from the tasks in scope. */
    private void updateCounters(List<Task> scope) {
        int pending = 0;
        int inProgress = 0;
        int done = 0;
        int overdue = 0;
        for (Task task : scope) {
            if (task.getStatus() == TaskStatus.COMPLETED) {
                done++;
            } else if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                inProgress++;
            } else {
                pending++;
            }
            if (task.isOverdue()) {
                overdue++;
            }
        }

        int total = scope.size();
        counterValues[0].setText(String.valueOf(total));
        counterValues[1].setText(String.valueOf(pending));
        counterValues[2].setText(String.valueOf(inProgress));
        counterValues[3].setText(String.valueOf(done));

        float share = total == 0 ? 0f : done / (float) total;
        progressBar.setValue(share);
        progressLabel.setText(Math.round(share * 100) + "%");
        String taskWord = total == 1 ? " task" : " tasks";
        footerLeft.setText(total + taskWord + "   |   " + overdue + " overdue   |   " + done + " completed");
    }

    /** Shown instead of the list when nothing matches the current filters. */
    private JComponent buildEmptyState() {
        Theme.Card card = new Theme.Card(new BorderLayout());
        card.setBorder(new EmptyBorder(44, 24, 44, 24));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JLabel message = Theme.title(emptyTitle(), 17, Theme.TEXT);
        message.setHorizontalAlignment(JLabel.CENTER);
        JLabel hint = Theme.label(emptyHint(), 12, Theme.MUTED, false);
        hint.setHorizontalAlignment(JLabel.CENTER);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        message.setAlignmentX(Component.CENTER_ALIGNMENT);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        text.add(message);
        text.add(Box.createVerticalStrut(6));
        text.add(hint);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    /** The headline of the empty state, which says why the list is empty. */
    private String emptyTitle() {
        if (!searchField.getText().trim().isEmpty()) {
            return "No tasks match your search";
        }
        if (starredOnly()) {
            return "No starred tasks yet";
        }
        if (selectedFilterIndex() > 0) {
            return "No tasks in this view";
        }
        return "Nothing here yet";
    }

    /** The line under the headline, which says what to do next. */
    private String emptyHint() {
        if (!searchField.getText().trim().isEmpty()) {
            return "Try another word, or clear the search field.";
        }
        if (starredOnly()) {
            return "Click the star on a task to keep it here.";
        }
        if (selectedFilterIndex() > 0) {
            return "Pick another status, or click \"New task\" to add one.";
        }
        return "Click \"New task\" to add the first one.";
    }

    // ==================================================================
    // Controls
    // ==================================================================

    private void selectFilter(int index) {
        for (int i = 0; i < filterChips.length; i++) {
            filterChips[i].setSelectedLook(i == index);
        }
    }

    private void selectSort(int index) {
        for (int i = 0; i < sortChips.length; i++) {
            sortChips[i].setSelectedLook(i == index);
        }
    }

    private void selectView(int index) {
        for (int i = 0; i < viewChips.length; i++) {
            viewChips[i].setSelectedLook(i == index);
        }
    }

    /** True when the tasks are shown as a table instead of as cards. */
    private boolean tableMode() {
        return viewChips[1].isSelectedLook();
    }

    /** True when only the marked tasks should be shown. */
    private boolean starredOnly() {
        return selectedFilterIndex() == 4;
    }

    /** Keeps the tasks the user marked with the star. */
    private List<Task> starred(List<Task> tasks) {
        List<Task> marked = new ArrayList<Task>();
        for (Task task : tasks) {
            if (task.isStarred()) {
                marked.add(task);
            }
        }
        return marked;
    }

    private TaskStatus selectedStatus() {
        int index = selectedFilterIndex();
        if (index == 1) {
            return TaskStatus.PENDING;
        }
        if (index == 2) {
            return TaskStatus.IN_PROGRESS;
        }
        if (index == 3) {
            return TaskStatus.COMPLETED;
        }
        return null;
    }

    private int selectedFilterIndex() {
        for (int i = 0; i < filterChips.length; i++) {
            if (filterChips[i].isSelectedLook()) {
                return i;
            }
        }
        return 0;
    }

    /** The chip the user picked decides the order the cards are shown in. */
    private ToDoManager.SortOrder selectedSortOrder() {
        return sortChips[1].isSelectedLook() ? ToDoManager.SortOrder.DUE_DATE : ToDoManager.SortOrder.PRIORITY;
    }

    // ==================================================================
    // Actions
    // ==================================================================

    /** Shows a short message in the bottom strip for a few seconds. */
    private void showToast(String message) {
        toastLabel.setText(message);
        toastCard.setVisible(true);
        if (toastTimer != null) {
            toastTimer.stop();
        }
        toastTimer = new Timer(3200, e -> toastCard.setVisible(false));
        toastTimer.setRepeats(false);
        toastTimer.start();
    }

    // ==================================================================
    // Small painted pieces
    // ==================================================================

    /** A thin rounded bar showing the share of finished tasks. */
    private static class ProgressBar extends JComponent {

        private float value;

        void setValue(float value) {
            this.value = Math.max(0f, Math.min(1f, value));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(Theme.PRIMARY_SOFT);
            g2.fillRoundRect(0, 0, w, h, h, h);
            int filled = Math.round(w * value);
            if (filled > 0) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, Math.max(filled, h), h, h, h);
            }
            g2.dispose();
        }
    }
}
