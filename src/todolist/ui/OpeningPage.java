package todolist.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Page 1 of the five: the opening page.
 *
 * <p>It asks for one optional thing - the name the program should call the user
 * by - and for nothing else: no account, no password, no role. The page shows
 * the mark, the name of the application, one line about what it does, the name
 * field and a single Start button. The button does not open a
 * second window any more: it moves the same window to the list page, which is
 * why the whole program reads as one product instead of a splash screen bolted
 * in front of a window.</p>
 *
 * <p>The page is painted from the same pieces as the rest of the program
 * ({@link Theme.Card}, {@link Theme.Badge}, {@link Theme.Button}), so it keeps
 * the rose and grey language of the list, the task page and the form.</p>
 *
 * @author To-Do List team
 */
public class OpeningPage extends JPanel {

    private final MainFrame frame;
    private final Theme.Button startButton = new Theme.Button("Start", Theme.Button.Variant.PRIMARY);
    private final Theme.Field nameField = new Theme.Field("Your name");

    /**
     * @param frame the window this page belongs to, used by the Start button
     */
    public OpeningPage(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;
        setOpaque(false);
        add(buildBackground(), BorderLayout.CENTER);
    }

    /** Called by the window every time this page comes on screen. */
    public void pageShown() {
        nameField.setText(todolist.core.ToDoManager.getInstance().getUserName());
        getRootPane().setDefaultButton(startButton);
        startButton.requestFocusInWindow();
    }

    // ==================================================================
    // Layout
    // ==================================================================

    private JComponent buildBackground() {
        Theme.GradientPanel background = new Theme.GradientPanel(new GridBagLayout());
        background.setBorder(new EmptyBorder(28, 28, 28, 28));

        Theme.Card card = new Theme.Card(new BorderLayout());
        card.setBorder(new EmptyBorder(42, 64, 36, 64));

        card.add(buildTop(), BorderLayout.NORTH);
        card.add(buildMiddle(), BorderLayout.CENTER);
        card.add(buildFooter(), BorderLayout.SOUTH);
        background.add(card);
        return background;
    }

    /** The logo itself, and the name of the product under it. */
    private JComponent buildTop() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        // The illustrated logo, bundled with the program, is the first thing on
        // the page: the notebook, the clock, the sprig and the word on its cloud.
        // It is loaded as a resource so it travels inside the jar.
        JLabel hero = new JLabel();
        java.net.URL logoUrl = OpeningPage.class.getResource("logo.png");
        if (logoUrl != null) {
            ImageIcon source = new ImageIcon(logoUrl);
            int width = 330;
            int height = Math.round(source.getIconHeight() * (float) width
                    / Math.max(1, source.getIconWidth()));
            hero.setIcon(new ImageIcon(source.getImage().getScaledInstance(
                    width, height, java.awt.Image.SCALE_SMOOTH)));
        }
        hero.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(hero);
        // No name of the product under the mark: the mark already carries it, and
        // the line under it says what the program does.
        return header;
    }

    /** The tagline of the application and the name field. */
    private JComponent buildMiddle() {
        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel tagline = Theme.label(Theme.TAGLINE, 12.5f, Theme.MUTED, false);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        middle.add(tagline);
        middle.add(Box.createVerticalStrut(26));

        JLabel ask = Theme.label("What should the app call you?", 11, Theme.MUTED, false);
        ask.setAlignmentX(Component.CENTER_ALIGNMENT);
        middle.add(ask);
        middle.add(Box.createVerticalStrut(8));

        JPanel fieldRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        fieldRow.setOpaque(false);
        fieldRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameField.setPreferredSize(new Dimension(250, 40));
        fieldRow.add(nameField);
        middle.add(fieldRow);
        return middle;
    }

    /** The single button of the page, and the hint that Enter does the same. */
    private JComponent buildFooter() {
        startButton.setPreferredSize(new Dimension(240, 48));
        startButton.addActionListener(e -> frame.start(nameField.getText()));

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBorder(new EmptyBorder(24, 0, 0, 0));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.add(startButton);
        column.add(row);
        column.add(Box.createVerticalStrut(12));

        JLabel hint = Theme.label("Press Enter or click Start", 11, Theme.FAINT, false);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(hint);
        return column;
    }
}
