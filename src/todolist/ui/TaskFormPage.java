package todolist.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import todolist.core.TaskFactory;
import todolist.model.RecurringTask;
import todolist.model.Task;
import todolist.model.TaskPriority;
import todolist.model.TaskType;
import todolist.model.UrgentTask;

/**
 * Page 4 of the five: the new task / edit task form.
 *
 * <p>It collects the fields the user typed, validates them, and then asks
 * {@link TaskFactory} to build the task. It does not add anything to the list
 * itself: it hands the finished task to the window, which decides whether the
 * task is new or an edit. The page is not a dialog any more - it fills the
 * window like the list does, so the form has room to breathe and the program
 * never opens a second window.</p>
 *
 * <p>The due date is chosen from a small calendar that opens under the field
 * and is painted in the colours of the program. The field itself stays
 * readable and a typed date still works, so a user who prefers the keyboard is
 * not slowed down.</p>
 *
 * <p>When an existing task is being edited the type combo is disabled, because
 * a task's concrete class cannot change after it has been created - the factory
 * decides that once, at creation time.</p>
 *
 * @author To-Do List team
 */
public class TaskFormPage extends JPanel {

    /** The pattern every date in the form is written in. */
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    /** The day names above the calendar grid, starting on Monday. */
    private static final String[] WEEKDAYS = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};

    private final MainFrame frame;

    /** The task being edited, or {@code null} when the user is creating one. */
    private Task original;

    private final JLabel pageTitle = Theme.title("New task", 22, Theme.TEXT);
    private final JLabel pageSubtitle = Theme.label(" ", 10, Theme.FAINT, false);

    private final Theme.Field titleField = new Theme.Field("What has to be done?");
    private final JTextArea descriptionArea = new JTextArea(3, 24);
    private final Theme.Combo<TaskType> typeCombo = new Theme.Combo<TaskType>(TaskType.values());
    /** Holds either the type combo or the fixed type of the task being edited. */
    private final JPanel typeHolder = new JPanel(new BorderLayout());
    private final Theme.Combo<TaskPriority> priorityCombo = new Theme.Combo<TaskPriority>(TaskPriority.values());
    private final Theme.Field dueField = new Theme.Field("Pick a date, or type 2026-12-31");
    private final Theme.Field extraField = new Theme.Field("7");
    private final JLabel extraLabel = new JLabel("Repeat every (days)");
    private final JPanel extraRow = new JPanel(new BorderLayout(10, 0));
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel dueHint = Theme.label("No due date chosen.", 11, Theme.FAINT, false);

    /** The colour the user picked for the task, or null for "Automatic". */
    private String chosenColour;
    private final Theme.Chip automaticChip = new Theme.Chip("Automatic");
    private final java.util.List<Swatch> swatches = new java.util.ArrayList<Swatch>();

    private final Theme.Button calendarButton = new Theme.Button("Calendar", Theme.Button.Variant.SECONDARY);
    private final Theme.Button cancelButton = new Theme.Button("Cancel", Theme.Button.Variant.SECONDARY);
    private final Theme.Button saveButton = new Theme.Button("Create task", Theme.Button.Variant.PRIMARY);

    /**
     * @param frame the window this page belongs to, used for navigation
     */
    public TaskFormPage(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;
        setOpaque(false);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        priorityCombo.setSelectedItem(TaskPriority.MEDIUM);
        typeCombo.setPreferredSize(new Dimension(220, 38));
        priorityCombo.setPreferredSize(new Dimension(220, 38));
        typeCombo.addActionListener(e -> updateExtraRow());

        titleField.addActionListener(e -> save());
        dueField.addActionListener(e -> save());
        extraField.addActionListener(e -> save());
        dueField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateDueHint();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateDueHint();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateDueHint();
            }
        });

        automaticChip.addActionListener(e -> {
            chosenColour = null;
            updateSwatches();
        });

        calendarButton.setFont(Theme.bold(12));
        calendarButton.addActionListener(e -> openCalendar());
        cancelButton.addActionListener(e -> cancel());
        saveButton.addActionListener(e -> save());

        // Esc leaves the form without saving, exactly like the Cancel button.
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel-form");
        getActionMap().put("cancel-form", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancel();
            }
        });
    }

    // ==================================================================
    // Opening the page
    // ==================================================================

    /**
     * Prepares the form for a new task or for an existing one.
     *
     * @param task       the task to edit, or {@code null} to create a new one
     * @param returnPage the page to go back to when the form closes
     */
    public void begin(Task task, String returnPage) {
        this.original = task;

        pageTitle.setText(task == null ? "New task" : "Edit task");
        pageSubtitle.setText(task == null
                ? "Fill in the details and the factory will build the right kind of task."
                : "The type of a task cannot be changed after it was created.");
        saveButton.setText(task == null ? "Create task" : "Save changes");

        errorLabel.setText(" ");
        titleField.setText("");
        descriptionArea.setText("");
        dueField.setText("");
        typeCombo.setEnabled(true);
        typeCombo.setSelectedItem(TaskType.SIMPLE);
        priorityCombo.setSelectedItem(TaskPriority.MEDIUM);
        extraField.setText("");
        chosenColour = null;

        if (task != null) {
            fillFrom(task);
        }
        showTypeField(task);
        updateExtraRow();
        updateDueHint();
        updateSwatches();
        revalidate();
        repaint();
    }

    /** Called by the window every time this page comes on screen. */
    public void pageShown() {
        getRootPane().setDefaultButton(saveButton);
        titleField.requestFocusInWindow();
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
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(3));
        titles.add(pageSubtitle);
        left.add(titles);
        header.add(left, BorderLayout.WEST);

        Theme.Button back = new Theme.Button("Back", Theme.Button.Variant.SECONDARY);
        back.setFont(Theme.bold(12));
        back.addActionListener(e -> cancel());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        right.setOpaque(false);
        right.add(back);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 28, 6, 28));

        Theme.Card card = new Theme.Card(new BorderLayout());
        card.setBorder(new EmptyBorder(24, 28, 24, 28));
        card.add(buildForm(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setUI(new Theme.FlatScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setOpaque(false);

        body.add(scroll, BorderLayout.CENTER);
        return body;
    }

    private JComponent buildForm() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        titleField.setPreferredSize(new Dimension(480, 38));
        form.add(fieldRow("Title", titleField));

        descriptionArea.setFont(Theme.regular(13));
        descriptionArea.setForeground(Theme.TEXT);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        descriptionArea.setBackground(Theme.SURFACE);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        descriptionScroll.getViewport().setBackground(Theme.SURFACE);
        descriptionScroll.setPreferredSize(new Dimension(480, 92));
        descriptionScroll.getVerticalScrollBar().setUI(new Theme.FlatScrollBarUI());
        descriptionScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        descriptionScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(fieldRow("Notes", descriptionScroll));

        // Type and priority side by side.
        JPanel typeAndPriority = new JPanel(new GridBagLayout());
        typeAndPriority.setOpaque(false);
        typeAndPriority.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.weightx = 1;
        left.fill = GridBagConstraints.HORIZONTAL;
        left.insets = new Insets(0, 0, 0, 10);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.weightx = 1;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.insets = new Insets(0, 10, 0, 0);
        typeAndPriority.add(labelled("Type", typeHolder), left);
        typeAndPriority.add(labelled("Priority", priorityCombo), right);
        form.add(typeAndPriority);
        form.add(Box.createVerticalStrut(14));

        // The colour of the task: the six swatches, or Automatic.
        form.add(buildColourRow());
        form.add(Box.createVerticalStrut(14));

        // The due date: the readable field, the calendar that fills it in, and
        // the line under them that says the same date in plain words.
        JPanel dueHolder = new JPanel();
        dueHolder.setOpaque(false);
        dueHolder.setLayout(new BoxLayout(dueHolder, BoxLayout.Y_AXIS));
        dueHolder.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dueCaption = Theme.label("Due date", 12, Theme.MUTED, true);
        dueCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        dueHolder.add(dueCaption);
        dueHolder.add(Box.createVerticalStrut(6));

        JPanel dueLine = new JPanel(new BorderLayout(8, 0));
        dueLine.setOpaque(false);
        dueLine.setAlignmentX(Component.LEFT_ALIGNMENT);
        dueField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        dueLine.add(dueField, BorderLayout.CENTER);
        calendarButton.setPreferredSize(new Dimension(120, 38));
        dueLine.add(calendarButton, BorderLayout.EAST);
        dueHolder.add(dueLine);
        dueHolder.add(Box.createVerticalStrut(6));
        dueHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        dueHolder.add(dueHint);
        dueHolder.setBorder(new EmptyBorder(0, 0, 14, 0));
        form.add(dueHolder);

        // The extra row only exists for urgent and recurring tasks.
        extraRow.setOpaque(false);
        extraRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        extraLabel.setFont(Theme.bold(12));
        extraLabel.setForeground(Theme.MUTED);
        extraRow.add(extraLabel, BorderLayout.NORTH);
        extraField.setPreferredSize(new Dimension(180, 38));
        extraRow.add(extraField, BorderLayout.WEST);
        form.add(extraRow);
        form.add(Box.createVerticalStrut(10));

        errorLabel.setFont(Theme.regular(12));
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(errorLabel);
        return form;
    }

    /** The six colours of the palette, plus Automatic which follows the urgency. */
    private JComponent buildColourRow() {
        JPanel holder = new JPanel();
        holder.setOpaque(false);
        holder.setLayout(new BoxLayout(holder, BoxLayout.Y_AXIS));
        holder.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel caption = Theme.label("Colour", 12, Theme.MUTED, true);
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        holder.add(caption);
        holder.add(Box.createVerticalStrut(6));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        automaticChip.setToolTipText("Use the colour of the urgency: rose, amber or green");
        row.add(automaticChip);
        for (int i = 0; i < Theme.PALETTE_NAMES.length; i++) {
            Swatch swatch = new Swatch(Theme.PALETTE_NAMES[i],
                    Theme.PALETTE_TINTS[i], Theme.PALETTE_ACCENTS[i]);
            swatches.add(swatch);
            row.add(swatch);
        }
        holder.add(row);
        holder.add(Box.createVerticalStrut(6));

        JLabel hint = Theme.label("Leave it on Automatic and the task takes the colour of its urgency.",
                11, Theme.FAINT, false);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        holder.add(hint);
        return holder;
    }

    /** Keeps the chips and the swatches in step with the colour the user has chosen. */
    private void updateSwatches() {
        automaticChip.setSelectedLook(chosenColour == null);
        for (Swatch swatch : swatches) {
            swatch.setSelectedLook(chosenColour != null && swatch.name.equalsIgnoreCase(chosenColour));
        }
    }

    /** One square of the palette: the pale tint inside, the deeper shade as its edge. */
    private final class Swatch extends JComponent {

        private final String name;
        private final Color tint;
        private final Color accent;
        private boolean selected;
        private boolean hover;

        Swatch(String name, Color tint, Color accent) {
            this.name = name;
            this.tint = tint;
            this.accent = accent;
            setPreferredSize(new Dimension(34, 34));
            setMinimumSize(new Dimension(34, 34));
            setMaximumSize(new Dimension(34, 34));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(name);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    chosenColour = Swatch.this.name;
                    updateSwatches();
                }
            });
        }

        void setSelectedLook(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(Theme.TEXT);
                g2.setStroke(new java.awt.BasicStroke(1.6f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            } else if (hover) {
                g2.setColor(Theme.BORDER);
                g2.setStroke(new java.awt.BasicStroke(1.2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            }
            g2.setColor(tint);
            g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 9, 9);
            g2.setColor(accent);
            g2.setStroke(new java.awt.BasicStroke(1.6f));
            g2.drawRoundRect(6, 6, getWidth() - 13, getHeight() - 13, 9, 9);
            g2.dispose();
        }
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 28, 14, 28));
        footer.add(cancelButton);
        footer.add(saveButton);
        return footer;
    }

    /** A caption above any component. */
    private JComponent labelled(String caption, JComponent field) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label = Theme.label(caption, 12, Theme.MUTED, true);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
        panel.add(field);
        return panel;
    }

    private JComponent fieldRow(String caption, JComponent field) {
        JComponent row = labelled(caption, field);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.add(row, BorderLayout.CENTER);
        wrapper.setBorder(new EmptyBorder(0, 0, 14, 0));
        return wrapper;
    }

    // ==================================================================
    // The calendar
    // ==================================================================

    /** Opens the small calendar under the Calendar button. */
    private void openCalendar() {
        final JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createEmptyBorder());
        popup.setOpaque(false);

        CalendarPanel calendar = new CalendarPanel(typedDate(), date -> {
            dueField.setText(date == null ? "" : date.toString());
            updateDueHint();
            popup.setVisible(false);
        });

        Theme.Card card = new Theme.Card(new BorderLayout());
        card.setBorder(new EmptyBorder(2, 2, 2, 2));
        card.add(calendar, BorderLayout.CENTER);
        popup.add(card);

        // The calendar is lined up with the right edge of the button and opens
        // upwards when there is no room for it under the field, so it always
        // stays inside the window.
        Dimension size = popup.getPreferredSize();
        int x = calendarButton.getWidth() - size.width;
        int y = calendarButton.getHeight() + 6;
        java.awt.Window window = SwingUtilities.getWindowAncestor(calendarButton);
        Point onScreen = calendarButton.getLocationOnScreen();
        if (window != null && onScreen.y + y + size.height > window.getY() + window.getHeight()) {
            y = -size.height - 6;
        }
        popup.show(calendarButton, x, y);
    }

    /** The date the user typed, or null when the field is empty or wrong. */
    private LocalDate typedDate() {
        String text = dueField.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    /** The line under the field: the date in words, or a nudge to pick one. */
    private void updateDueHint() {
        String text = dueField.getText().trim();
        if (text.isEmpty()) {
            dueHint.setText("No due date chosen. A task can have none.");
            dueHint.setForeground(Theme.FAINT);
            return;
        }
        LocalDate date = typedDate();
        if (date == null) {
            dueHint.setText("That is not a date yet. The calendar can fill it in.");
            dueHint.setForeground(Theme.DANGER);
            return;
        }
        dueHint.setText("Due " + date.format(DAY) + "  \u00b7  " + weekdayOf(date));
        dueHint.setForeground(Theme.PRIMARY);
    }

    private static String weekdayOf(LocalDate date) {
        return date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH);
    }

    /**
     * The painted month view: a title with the two arrows, the weekday row and
     * the days. Picking a day fills the field in and closes the popup.
     */
    private final class CalendarPanel extends JPanel {

        private final Consumer<LocalDate> onPick;
        private final LocalDate today = LocalDate.now();
        private YearMonth month;
        private LocalDate selected;

        CalendarPanel(LocalDate initial, Consumer<LocalDate> onPick) {
            super(new BorderLayout(0, 10));
            this.onPick = onPick;
            this.selected = initial;
            this.month = YearMonth.from(initial == null ? today : initial);
            setOpaque(false);
            setBorder(new EmptyBorder(14, 16, 12, 16));
            setPreferredSize(new Dimension(296, 306));
            rebuild();
        }

        /** Redraws the whole month, which is what the two arrows do. */
        private void rebuild() {
            removeAll();
            add(buildMonthBar(), BorderLayout.NORTH);
            add(buildDays(), BorderLayout.CENTER);
            add(buildShortcuts(), BorderLayout.SOUTH);
            revalidate();
            repaint();
        }

        private JComponent buildMonthBar() {
            JPanel bar = new JPanel(new BorderLayout());
            bar.setOpaque(false);

            Theme.Chip previous = new Theme.Chip("<");
            previous.addActionListener(e -> {
                month = month.minusMonths(1);
                rebuild();
            });
            Theme.Chip next = new Theme.Chip(">");
            next.addActionListener(e -> {
                month = month.plusMonths(1);
                rebuild();
            });

            JLabel title = Theme.label(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)),
                    12, Theme.TEXT, true);
            title.setHorizontalAlignment(JLabel.CENTER);

            bar.add(previous, BorderLayout.WEST);
            bar.add(title, BorderLayout.CENTER);
            bar.add(next, BorderLayout.EAST);
            return bar;
        }

        private JComponent buildDays() {
            JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
            grid.setOpaque(false);

            for (String name : WEEKDAYS) {
                JLabel label = Theme.label(name, 9.5f, Theme.FAINT, true);
                label.setHorizontalAlignment(JLabel.CENTER);
                grid.add(label);
            }

            DayOfWeek first = month.atDay(1).getDayOfWeek();
            for (int i = 1; i < first.getValue(); i++) {
                grid.add(new JPanel());
            }
            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                final LocalDate date = month.atDay(day);
                grid.add(new DayCell(date,
                        date.equals(selected),
                        date.equals(today),
                        () -> {
                            selected = date;
                            onPick.accept(date);
                        }));
            }
            return grid;
        }

        private JComponent buildShortcuts() {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            row.setOpaque(false);

            Theme.Button clear = new Theme.Button("No date", Theme.Button.Variant.GHOST);
            clear.setFont(Theme.bold(11));
            clear.setBorder(new EmptyBorder(4, 8, 4, 8));
            clear.addActionListener(e -> {
                selected = null;
                onPick.accept(null);
            });

            Theme.Button todayButton = new Theme.Button("Today", Theme.Button.Variant.GHOST);
            todayButton.setFont(Theme.bold(11));
            todayButton.setBorder(new EmptyBorder(4, 8, 4, 8));
            todayButton.addActionListener(e -> {
                selected = today;
                month = YearMonth.from(today);
                onPick.accept(today);
            });

            row.add(clear);
            row.add(todayButton);
            return row;
        }
    }

    /** One square of the calendar: a day number that can be clicked. */
    private static final class DayCell extends JComponent {

        private final int day;
        private final boolean selected;
        private final boolean today;
        private final Runnable onClick;
        private boolean hover;

        DayCell(LocalDate date, boolean selected, boolean today, Runnable onClick) {
            this.day = date.getDayOfMonth();
            this.selected = selected;
            this.today = today;
            this.onClick = onClick;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(date.format(DAY));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(30, 28);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (selected) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, w, h, 9, 9);
            } else if (hover) {
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fillRoundRect(0, 0, w, h, 9, 9);
            }
            g2.setFont(Theme.bold(11.5f));
            Color colour = selected ? Color.WHITE : (today ? Theme.PRIMARY : Theme.TEXT);
            g2.setColor(colour);
            java.awt.FontMetrics metrics = g2.getFontMetrics();
            String text = String.valueOf(day);
            int x = (w - metrics.stringWidth(text)) / 2;
            int y = (h + metrics.getAscent() - metrics.getDescent()) / 2;
            g2.drawString(text, x, y);
            if (today && !selected) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(w / 2 - 5, h - 5, 10, 2, 2, 2);
            }
            g2.dispose();
        }
    }

    // ==================================================================
    // Behaviour
    // ==================================================================

    /**
     * Shows the type as a combo box for a new task, and as a fixed label when an
     * existing task is being edited: the concrete class of a task is chosen once,
     * by the factory, and cannot be changed afterwards.
     */
    private void showTypeField(Task task) {
        typeHolder.setOpaque(false);
        typeHolder.removeAll();
        if (task == null) {
            typeCombo.setEnabled(true);
            typeHolder.add(typeCombo, BorderLayout.CENTER);
        } else {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
            row.setOpaque(false);
            row.add(new Theme.Pill(task.getType().getLabel(), Theme.MUTED,
                    new Color(0xF5, 0xF9, 0xF8)));
            row.add(Theme.label("fixed when the task was created", 10.5f, Theme.FAINT, false));
            typeHolder.add(row, BorderLayout.WEST);
        }
        typeHolder.revalidate();
        typeHolder.repaint();
    }

    /** Shows the right extra field for the selected type. */
    private void updateExtraRow() {
        TaskType type = (TaskType) typeCombo.getSelectedItem();
        if (type == TaskType.URGENT) {
            extraLabel.setText("Finish within (hours)");
            if (original instanceof UrgentTask) {
                extraField.setText(String.valueOf(((UrgentTask) original).getDeadlineHours()));
            } else if (extraField.getText().trim().isEmpty()) {
                extraField.setText(String.valueOf(UrgentTask.DEFAULT_HOURS));
            }
            extraRow.setVisible(true);
        } else if (type == TaskType.RECURRING) {
            extraLabel.setText("Repeat every (days)");
            if (original instanceof RecurringTask) {
                extraField.setText(String.valueOf(((RecurringTask) original).getRepeatEveryDays()));
            } else if (extraField.getText().trim().isEmpty()) {
                extraField.setText(String.valueOf(RecurringTask.DEFAULT_INTERVAL_DAYS));
            }
            extraRow.setVisible(true);
        } else {
            extraRow.setVisible(false);
        }
        if (isVisible()) {
            revalidate();
        }
    }

    private void fillFrom(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        typeCombo.setSelectedItem(task.getType());
        typeCombo.setEnabled(false);
        priorityCombo.setSelectedItem(task.getPriority());
        dueField.setText(task.getDueDate() == null ? "" : task.getDueDate().toString());
        extraField.setText(String.valueOf(task.getExtraValue()));
        chosenColour = task.getColour();
        updateExtraRow();
        updateSwatches();
    }

    private void cancel() {
        frame.closeForm();
    }

    private void save() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Please type a title for the task.");
            titleField.requestFocusInWindow();
            return;
        }

        LocalDate due = null;
        String dueText = dueField.getText().trim();
        if (!dueText.isEmpty()) {
            try {
                due = LocalDate.parse(dueText);
            } catch (DateTimeParseException ex) {
                showError("The due date must look like 2026-12-31, or pick it from the calendar.");
                dueField.requestFocusInWindow();
                return;
            }
        }

        TaskType type = original == null ? (TaskType) typeCombo.getSelectedItem() : original.getType();
        int extra = 0;
        if (type != TaskType.SIMPLE) {
            try {
                extra = Integer.parseInt(extraField.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Please type a whole number, for example 24 or 7.");
                extraField.requestFocusInWindow();
                return;
            }
            if (extra <= 0) {
                showError("The number must be at least 1.");
                extraField.requestFocusInWindow();
                return;
            }
        }

        TaskPriority priority = (TaskPriority) priorityCombo.getSelectedItem();

        if (original == null) {
            // The factory decides which concrete class to build.
            Task created = TaskFactory.create(type, title, descriptionArea.getText(),
                    priority, due, extra);
            created.setColour(chosenColour);
            frame.submitForm(null, created);
        } else {
            original.setTitle(title);
            original.setDescription(descriptionArea.getText());
            original.setPriority(priority);
            original.setDueDate(due);
            if (original instanceof UrgentTask) {
                ((UrgentTask) original).setDeadlineHours(extra);
            }
            if (original instanceof RecurringTask) {
                ((RecurringTask) original).setRepeatEveryDays(extra);
            }
            original.setColour(chosenColour);
            frame.submitForm(original, original);
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}
