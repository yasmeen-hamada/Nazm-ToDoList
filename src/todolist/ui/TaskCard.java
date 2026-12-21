package todolist.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import todolist.model.Task;
import todolist.model.TaskPriority;
import todolist.model.TaskType;

/**
 * One row in the task list: a white card that reads in two lines.
 *
 * <p>The first line carries the tick box, the title and the status pill. The
 * second line carries the small facts in a quieter voice - the type, the
 * priority and the due date, followed by the notes cut to one line - and the
 * three actions on the right. Nothing on the card is louder than the rose of
 * the program: the colour of a task appears only as the band on the left edge
 * and as the small dot in front of its type.</p>
 *
 * <p>The card is a pure view. It never changes a task itself; it reports the
 * click back to the list page through the {@link Actions} interface, and the
 * page decides what to do. That keeps the status workflow in one place and
 * the drawing in another.</p>
 *
 * @author To-Do List team
 */
public class TaskCard extends Theme.Card {

    /** The things a card can ask the list page to do. */
    public interface Actions {

        /** The user clicked the card itself: open the task on its own page. */
        void onOpen(Task task);

        /** The user clicked the status pill: move the task to its next status. */
        void onAdvance(Task task);

        /** The user ticked or unticked the box: the task is done, or open again. */
        void onToggleDone(Task task);

        /** The user clicked "Edit". */
        void onEdit(Task task);

        /** The user clicked "Delete". */
        void onDelete(Task task);

        /** The user clicked the star: mark the task as important, or clear it. */
        void onStar(Task task);
    }

    /** Colour of a marked star, and the pale background behind it. */
    private static final Color STAR_ON = new Color(0xA0, 0x6E, 0x1E);
    private static final Color STAR_ON_SOFT = new Color(0xFA, 0xF0, 0xDC);

    private final Task task;
    private boolean hovered;

    /**
     * @param task    the task this card shows
     * @param actions what the card asks the window to do
     */
    public TaskCard(Task task, Actions actions) {
        super(new BorderLayout(14, 0));
        this.task = task;

        setBorder(new EmptyBorder(12, 18, 12, 14));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setToolTipText("Open this task");
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    actions.onOpen(task);
                }
            }
        });

        add(buildDoneBox(actions), BorderLayout.WEST);
        add(buildLines(actions), BorderLayout.CENTER);

        Dimension preferred = getPreferredSize();
        setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
    }

    /** The tick box that finishes the task, level with the title. */
    private JPanel buildDoneBox(final Actions actions) {
        Theme.Check done = new Theme.Check(task.isCompleted());
        done.setToolTipText(task.isCompleted()
                ? "Untick to reopen the task" : "Tick when the task is done");
        done.addActionListener(e -> actions.onToggleDone(task));

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.setBorder(new EmptyBorder(2, 0, 0, 0));
        holder.add(done, BorderLayout.NORTH);
        return holder;
    }

    /** The two lines of the card: title and pill above, facts and actions below. */
    private JPanel buildLines(final Actions actions) {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        column.add(buildTitleLine(actions));
        column.add(Box.createVerticalStrut(6));
        column.add(buildFactLine(actions));
        return column;
    }

    /** Line one: the title on the left, the status pill on the right. */
    private JPanel buildTitleLine(final Actions actions) {
        JPanel line = new JPanel(new BorderLayout(12, 0));
        line.setOpaque(false);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);

        // The title is shortened on the card and kept whole in the tooltip and on
        // the task page, so a very long title - in English or in Arabic - cannot
        // push the card wider than the window. A finished task is struck through
        // as well as faded, so "done" is obvious at a glance.
        String cardTitle = shorten(task.getTitle(), 58);
        Theme.Title title = new Theme.Title(cardTitle, 17,
                task.isCompleted() ? Theme.FAINT : Theme.TEXT);
        title.setToolTipText(task.getTitle());
        title.setStruck(task.isCompleted());
        line.add(title, BorderLayout.CENTER);

        Theme.PillButton status = new Theme.PillButton(
                task.getStatus().getLabel(),
                task.getStatus().getTextColor(),
                task.getStatus().getSoftColor());
        status.setToolTipText("Move this task to its next status");
        status.addActionListener(e -> actions.onAdvance(task));
        JPanel holder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        holder.setOpaque(false);
        holder.add(status);
        line.add(holder, BorderLayout.EAST);
        return line;
    }

    /** Line two: the small facts and the notes on the left, the actions on the right. */
    private JPanel buildFactLine(final Actions actions) {
        JPanel line = new JPanel(new BorderLayout(12, 0));
        line.setOpaque(false);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel facts = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        facts.setOpaque(false);

        JComponent dot = dot(accentColor());
        JPanel dotHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        dotHolder.setOpaque(false);
        dotHolder.setBorder(new EmptyBorder(5, 1, 0, 8));
        dotHolder.add(dot);
        facts.add(dotHolder);

        JLabel meta = new JLabel(task.getType().getLabel()
                + "  \u00b7  " + task.getPriority().getLabel()
                + "  \u00b7  " + task.getDueLabel());
        meta.setFont(Theme.regular(11.5f));
        meta.setForeground(Theme.MUTED);
        facts.add(meta);

        if (!task.getDescription().isEmpty()) {
            JLabel notes = new JLabel("  \u00b7  " + shorten(task.getDescription(), 72));
            notes.setFont(Theme.regular(11.5f));
            notes.setForeground(Theme.FAINT);
            notes.setToolTipText(task.getDescription());
            facts.add(notes);
        }
        line.add(facts, BorderLayout.CENTER);
        line.add(buildActions(actions), BorderLayout.EAST);
        return line;
    }

    /** The star, the edit and the delete of this card, quiet and on the right. */
    private JPanel buildActions(final Actions actions) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        panel.setOpaque(false);

        Theme.PillButton star = new Theme.PillButton("",
                task.isStarred() ? STAR_ON : Theme.FAINT,
                task.isStarred() ? STAR_ON_SOFT : Theme.BG);
        star.setBorder(new EmptyBorder(4, 6, 4, 6));
        star.setIcon(Theme.starIcon(task.isStarred(), task.isStarred() ? STAR_ON : Theme.FAINT, 13));
        star.setToolTipText(task.isStarred() ? "Remove the star" : "Mark as important");
        star.addActionListener(e -> actions.onStar(task));
        panel.add(star);

        Theme.Button edit = new Theme.Button("Edit", Theme.Button.Variant.GHOST);
        edit.setFont(Theme.bold(10.5f));
        edit.setBorder(new EmptyBorder(4, 7, 4, 7));
        edit.addActionListener(e -> actions.onEdit(task));
        panel.add(edit);

        Theme.Button delete = new Theme.Button("Delete", Theme.Button.Variant.DANGER);
        delete.setFont(Theme.bold(10.5f));
        delete.setBorder(new EmptyBorder(4, 7, 4, 7));
        delete.addActionListener(e -> actions.onDelete(task));
        panel.add(delete);
        return panel;
    }

    /** The small dot that carries the colour of the task into the second line. */
    static JComponent dot(final Color colour) {
        JComponent dot = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(colour);
                g2.fillOval(0, 0, 7, 7);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(7, 7));
        return dot;
    }

    /**
     * The colour that tells the user how urgent this task is: a muted rose for
     * an urgent task, sand for a high priority one, slate for the rest, and a
     * calm sage once it is done. The same colour paints the band on the left
     * edge and the dot in front of the type.
     */
    private Color accentColor() {
        return Theme.accentFor(task.getColour(),
                task.getType() == TaskType.URGENT,
                task.getPriority() == TaskPriority.HIGH,
                task.isCompleted());
    }

    /** The pale tint of the same hue, used as a wash on a finished card. */
    private Color tintColor() {
        return Theme.tintFor(task.getColour(),
                task.getType() == TaskType.URGENT,
                task.getPriority() == TaskPriority.HIGH,
                task.isCompleted());
    }

    private static String shorten(String text, int max) {
        String oneLine = text.replace('\n', ' ').trim();
        return oneLine.length() <= max ? oneLine : oneLine.substring(0, max - 3) + "...";
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Draws the band on the left edge, the wash of a finished card, and the hover outline. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        java.awt.Shape rounded = new java.awt.geom.RoundRectangle2D.Float(
                1, 1, getWidth() - 3, getHeight() - 4, 18, 18);
        java.awt.Shape previousClip = g2.getClip();
        g2.clip(rounded);
        // A finished task carries a very light wash of its calm colour, so "done"
        // reads before any word is read. Every other card stays white.
        if (task.isCompleted()) {
            g2.setColor(tintColor());
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.setClip(previousClip);

        // The colour of the task runs down the left edge, inside the card.
        g2.setColor(accentColor());
        g2.fillRoundRect(1, 10, 4, getHeight() - 22, 4, 4);

        if (hovered) {
            g2.setColor(Theme.mix(Theme.PRIMARY, Theme.SURFACE, 0.22f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 3, 18, 18);
        }
        g2.dispose();
    }
}
