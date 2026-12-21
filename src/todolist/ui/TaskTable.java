package todolist.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import todolist.model.Task;

/**
 * The same tasks as {@link TaskCard}, drawn as a table with one row per task.
 *
 * <p>The table is a second view of the list and nothing more: the list page
 * hands it the tasks that survived the search, the status filter and the sort
 * order, and it draws those rows in that order. It keeps no tasks of its own,
 * so the two views can never disagree about what is on screen.</p>
 *
 * <p>A row behaves like a card. The first column is the tick box that finishes
 * the task, the second is the star that marks it as important, a click on any
 * other cell opens the task on its own page, and the Delete key asks to delete
 * the highlighted row - all through the same {@link TaskCard.Actions} object
 * the cards use, so the behaviour and the confirmation question stay in one
 * place.</p>
 *
 * @author To-Do List team
 */
public class TaskTable extends Theme.Card {

    /** The column titles, in the order the user reads them. */
    private static final String[] COLUMNS = {
            "", "", "Title", "Type", "Priority", "Due", "Status"};

    /** Colour of a marked star. */
    private static final Color STAR_ON = new Color(0xA0, 0x6E, 0x1E);

    private final Model model = new Model();
    private final JTable table;
    private final TaskCard.Actions actions;


    /**
     * Builds the empty table. The tasks arrive later, on every refresh.
     *
     * @param actions what a row asks the list page to do when it is clicked
     */
    public TaskTable(TaskCard.Actions actions) {
        super(new BorderLayout());
        this.actions = actions;
        setBorder(new EmptyBorder(10, 10, 10, 10));

        table = new JTable(model);
        styleTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setUI(new Theme.FlatScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        add(scroll, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int column = table.columnAtPoint(e.getPoint());
                if (row < 0 || !javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                if (column == 0) {
                    // The tick box: one click finishes the task, another reopens it.
                    actions.onToggleDone(model.getTask(row));
                } else if (column == 1) {
                    // The star: one click marks the task as important.
                    actions.onStar(model.getTask(row));
                } else {
                    actions.onOpen(model.getTask(row));
                }
            }
        });
        table.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    deleteSelected();
                }
            }
        });
    }

    /**
     * Shows a new set of tasks. The order of the list is the order of the rows,
     * so the table always matches the chips and the search field.
     *
     * @param tasks the tasks to show, already filtered and sorted
     */
    public void setTasks(List<Task> tasks) {
        model.setTasks(tasks);
    }

    /** Applies the fonts, colours and row sizes of the rest of the window. */
    private void styleTable() {
        table.setOpaque(false);
        table.setFont(Theme.regular(12));
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.SURFACE);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Theme.BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(false);
        table.setFocusable(true);
        table.setDefaultRenderer(Object.class, new RowRenderer());

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());

        int[] widths = {40, 34, 300, 96, 96, 150, 130};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Asks to delete the highlighted row. */
    private void deleteSelected() {
        Task task = selectedTask();
        if (task != null) {
            actions.onDelete(task);
        }
    }

    /** The task under the highlighted row, or null when nothing is highlighted. */
    private Task selectedTask() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getTask(row);
    }

    /**
     * The rows of the table. It holds the list it was given and reports the
     * fields the columns ask for, which is the whole of its work.
     */
    private static class Model extends AbstractTableModel {

        private List<Task> tasks = new ArrayList<Task>();

        void setTasks(List<Task> tasks) {
            this.tasks = tasks == null ? new ArrayList<Task>() : tasks;
            fireTableDataChanged();
        }

        Task getTask(int row) {
            return tasks.get(row);
        }

        /**
         * The due label without its leading word, because the column title
         * already says that this is the date. The rest of the label is left as
         * the cards write it, so both views read the same.
         *
         * @param task the task whose date is shown
         * @return the label as the card would show it, minus "Due "
         */
        private static String shortDueLabel(Task task) {
            String label = task.getDueLabel();
            return label.startsWith("Due ") ? label.substring(4) : label;
        }

        @Override
        public int getRowCount() {
            return tasks.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Object getValueAt(int row, int column) {
            Task task = tasks.get(row);
            switch (column) {
                case 0:
                    return task.isCompleted() ? Boolean.TRUE : Boolean.FALSE;
                case 1:
                    return task.isStarred() ? Boolean.TRUE : Boolean.FALSE;
                case 2:
                    return task.getTitle();
                case 3:
                    return task.getType().getLabel();
                case 4:
                    return task.getPriority().getLabel();
                case 5:
                    return shortDueLabel(task);
                case 6:
                    return task.getStatus().getLabel();
                default:
                    return "";
            }
        }
    }

    /** One body cell: same padding everywhere, with the status and priority in their own colour. */
    private class RowRenderer extends DefaultTableCellRenderer {

        /** True when this cell is the title of a finished task, which is struck through. */
        private boolean struck;

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(
                    source, value, selected, focused, row, column);
            cell.setIcon(null);
            boolean narrow = column == 0 || column == 1;
            cell.setBorder(new EmptyBorder(0, narrow ? 6 : 10, 0, narrow ? 2 : 10));
            cell.setFont(column == 2 ? Theme.bold(12) : Theme.regular(12));
            cell.setHorizontalAlignment(narrow ? JLabel.CENTER : JLabel.LEFT);

            Task task = model.getTask(row);
            Color foreground = Theme.TEXT;
            if (column == 0) {
                cell.setText("");
                cell.setIcon(Theme.checkIcon(task.isCompleted(),
                        task.isCompleted() ? Theme.DONE_ACCENT : Theme.FAINT, 16));
            } else if (column == 1) {
                cell.setText("");
                cell.setIcon(Theme.starIcon(task.isStarred(),
                        task.isStarred() ? STAR_ON : Theme.FAINT, 14));
            } else if (column == 4) {
                foreground = task.getPriority().getColor();
            } else if (column == 6) {
                foreground = task.getStatus().getTextColor();
            } else if (task.isCompleted() && column == 2) {
                foreground = Theme.FAINT;
            }
            // The title of a finished task carries a line through it, the same way
            // the card does, so both views read "done" the same way.
            struck = task.isCompleted() && column == 2;
            cell.setForeground(selected ? Theme.TEXT : foreground);
            cell.setBackground(selected ? Theme.SELECTION
                    : (row % 2 == 0 ? Theme.SURFACE : Theme.SURFACE_ALT));
            return cell;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!struck || getText() == null || getText().isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            java.awt.FontMetrics metrics = g2.getFontMetrics(getFont());
            int width = metrics.stringWidth(getText());
            int x = getInsets().left;
            int baseline = getInsets().top
                    + (getHeight() - getInsets().top - getInsets().bottom - metrics.getHeight()) / 2
                    + metrics.getAscent();
            int y = baseline - Math.round(metrics.getAscent() * 0.30f);
            g2.setColor(getForeground());
            g2.setStroke(new java.awt.BasicStroke(1.4f, java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND));
            g2.drawLine(x, y, x + width, y);
            g2.dispose();
        }
    }

    /** The column titles, in the small caps look of the other section headers. */
    private static class HeaderRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(
                    source, value, false, false, row, column);
            cell.setOpaque(true);
            cell.setBackground(Theme.PRIMARY_SOFT);
            cell.setForeground(Theme.PRIMARY);
            cell.setFont(Theme.bold(11));
            boolean narrow = column == 0 || column == 1;
            cell.setBorder(new EmptyBorder(0, narrow ? 4 : 10, 0, narrow ? 2 : 10));
            cell.setHorizontalAlignment(narrow ? JLabel.CENTER : JLabel.LEFT);
            return cell;
        }
    }
}
