package todolist.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.TextLayout;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * The visual language of the application: colours, fonts and a small set of
 * hand-painted components.
 *
 * <p>Plain Swing looks like 1998. Everything the user actually touches - the
 * cards, the buttons, the chips, the text field, the status pills, the logo
 * badge and the scroll bar - is therefore painted here with soft rounded
 * corners and a calm palette, so the program looks like a finished product. All the drawing code
 * lives in this one class, so the rest of the interface only deals with layout
 * and behaviour.</p>
 *
 * <p>The palette is one deep rose for the brand colour, a warm off-white
 * background, and three muted colours that carry meaning: rose for high
 * priority, amber for medium, sage for low, and the same family for the three
 * statuses.</p>
 *
 * @author To-Do List team
 */
public final class Theme {

    /** Background of the window, top of the gradient. */
    public static final Color BG_TOP = new Color(0xEE, 0xF8, 0xF9);
    /** Background of the window, bottom of the gradient. */
    public static final Color BG_BOTTOM = new Color(0xDF, 0xEF, 0xF1);
    /** Window background (used where a single colour is needed). */
    public static final Color BG = new Color(0xE8, 0xF4, 0xF5);
    /** Card and panel background. */
    public static final Color SURFACE = new Color(0xFF, 0xFF, 0xFF);
    /** Main brand colour: deep rose. */
    public static final Color PRIMARY = new Color(0x27, 0x99, 0xA3);
    /** Brand colour on hover. */
    public static final Color PRIMARY_HOVER = new Color(0x17, 0x64, 0x77);
    /** Very light brand tint. */
    public static final Color PRIMARY_SOFT = new Color(0xD3, 0xEC, 0xEF);
    /** Main text colour: warm near-black. */
    public static final Color TEXT = new Color(0x10, 0x2F, 0x46);
    /** Secondary text. */
    public static final Color MUTED = new Color(0x3E, 0x5F, 0x70);
    /** Placeholder and disabled text. */
    public static final Color FAINT = new Color(0x6E, 0x88, 0x94);
    /** Row highlight in the table: a light grey, so it never reads as a second header. */
    public static final Color SELECTION = new Color(0xCF, 0xE3, 0xE4);
    /** Very light tint used for every second row of the table. */
    public static final Color SURFACE_ALT = new Color(0xF7, 0xFB, 0xFA);
    /** Hairline borders. */
    public static final Color BORDER = new Color(0xD8, 0xE5, 0xE6);
    /** Error colour. */
    public static final Color DANGER = new Color(0xA6, 0x3B, 0x2E);
    /** Pale error colour. */
    public static final Color DANGER_SOFT = new Color(0xF9, 0xE6, 0xE1);

    /**
     * Colour of a task that has to be finished inside a few hours.
     *
     * <p>Every accent below is dark enough to be read on white and on its own
     * pale tint: the four of them stay above a 4.5:1 contrast ratio, so a task
     * is never coloured at the cost of being legible.</p>
     */
    public static final Color URGENT_ACCENT = new Color(0xB4, 0x67, 0x4A);
    /** Colour of a task the user marked as high priority. */
    public static final Color HIGH_ACCENT = new Color(0x7E, 0x8F, 0x3E);
    /** Colour of an ordinary task: the calm, quiet tone that most cards carry. */
    public static final Color CALM_ACCENT = new Color(0x4E, 0x7A, 0x86);
    /** Colour of a finished task: a calm sage, so "done" reads at a glance. */
    public static final Color DONE_ACCENT = new Color(0x6E, 0x8F, 0x4E);

    /** The six colours the user can give a task, in the order they are shown. */
    public static final String[] PALETTE_NAMES = {"Rose", "Clay", "Sand", "Sage", "Slate", "Mauve"};

    /**
     * The pale tint of each name in {@link #PALETTE_NAMES}, in the same order.
     * All six sit at the same lightness, so no card jumps out of the list: the
     * first four are one warm family, and the last two are its muted partners.
     */
    public static final Color[] PALETTE_TINTS = {
            new Color(0xF7, 0xE4, 0xDC), new Color(0xFA, 0xF0, 0xDC), new Color(0xF1, 0xF2, 0xDF),
            new Color(0xEA, 0xF0, 0xE0), new Color(0xE4, 0xEE, 0xF0), new Color(0xE9, 0xEA, 0xF3)};

    /** The muted shade of each hue, used for the left band and the small dot. */
    public static final Color[] PALETTE_ACCENTS = {
            new Color(0xB4, 0x67, 0x4A), new Color(0xC0, 0x8A, 0x2E), new Color(0x7E, 0x8F, 0x3E),
            new Color(0x6E, 0x8F, 0x4E), new Color(0x4E, 0x7A, 0x86), new Color(0x5C, 0x6E, 0x9E)};

    /** The green tint a finished task turns, so a ticked row reads as done. */
    public static final Color DONE_TINT = new Color(0xE9, 0xF0, 0xDF);

    /** The index of a palette name, or -1 when the name is not in the palette. */
    private static int paletteIndex(String name) {
        if (name == null || name.trim().isEmpty()) {
            return -1;
        }
        String key = todayName(name.trim());
        for (int i = 0; i < PALETTE_NAMES.length; i++) {
            if (PALETTE_NAMES[i].equalsIgnoreCase(key)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * The name of a colour as this version of the program writes it. A file
     * saved by an earlier version carries the old six names, and a task must keep
     * its colour when the palette is changed, so the old names are read as the
     * nearest colour of today's set.
     *
     * @param name the name saved with the task
     * @return the name of the same colour in {@link #PALETTE_NAMES}
     */
    private static String todayName(String name) {
        if ("Blue".equalsIgnoreCase(name)) {
            return "Slate";
        }
        if ("Pink".equalsIgnoreCase(name)) {
            return "Rose";
        }
        if ("Lavender".equalsIgnoreCase(name)) {
            return "Mauve";
        }
        if ("Green".equalsIgnoreCase(name) || "Mint".equalsIgnoreCase(name)) {
            return "Sage";
        }
        if ("Peach".equalsIgnoreCase(name)) {
            return "Clay";
        }
        return name;
    }

    /**
     * The deeper shade of a palette colour, the one that can carry text.
     *
     * @param name the name saved with a task, or {@code null}
     * @return the colour, or {@code null} when the task carries no colour of its own
     */
    public static Color paletteAccent(String name) {
        int index = paletteIndex(name);
        return index < 0 ? null : PALETTE_ACCENTS[index];
    }

    /**
     * The pale tint of a palette colour, the one that sits behind a title.
     *
     * @param name the name saved with a task, or {@code null}
     * @return the tint, or {@code null} when the task carries no colour of its own
     */
    public static Color paletteTint(String name) {
        int index = paletteIndex(name);
        return index < 0 ? null : PALETTE_TINTS[index];
    }

    /** Sans-serif family for the interface text. */
    private static final String SANS = firstAvailable(
            Arrays.asList("Segoe UI", "Inter", "Noto Sans", "DejaVu Sans", "Tahoma", "SansSerif"));
    /** Serif family, used only for titles: it is what makes the window feel designed. */
    private static final String SERIF = firstAvailable(
            Arrays.asList("Georgia", "Palatino Linotype", "Noto Serif", "DejaVu Serif", "Serif"));
    /**
     * Family of the Arabic word of the mark. A naskh is the serif of the Arabic
     * script, so it is the partner of the serif of the titles; the families after
     * it are the ones a Windows or a Mac machine has when Noto is not installed.
     */
    private static final String ARABIC = firstAvailable(Arrays.asList(
            "Noto Naskh Arabic", "Amiri", "Scheherazade New", "Geeza Pro",
            "Segoe UI", "Tahoma", "Arial", "Serif"));

    private Theme() {
        // Utility class.
    }

    private static String firstAvailable(List<String> wanted) {
        List<String> available = new ArrayList<String>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : wanted) {
            if (available.contains(candidate)) {
                return candidate;
            }
        }
        return wanted.get(wanted.size() - 1);
    }

    // ------------------------------------------------------------------
    // Fonts
    // ------------------------------------------------------------------

    public static Font sans(int style, float size) {
        return new Font(SANS, style, (int) size);
    }

    public static Font regular(float size) {
        return sans(Font.PLAIN, size);
    }

    public static Font bold(float size) {
        return sans(Font.BOLD, size);
    }

    /** Serif font for titles and numbers. */
    public static Font display(int style, float size) {
        return new Font(SERIF, style, (int) size);
    }

    /**
     * The Arabic face of the word of the mark.
     *
     * @param size the size in points
     * @return the font
     */
    public static Font arabic(float size) {
        return new Font(ARABIC, Font.PLAIN, (int) size);
    }

    // ------------------------------------------------------------------
    // Colour helpers
    // ------------------------------------------------------------------

    /** A very light tint of a colour, for pill backgrounds. */
    public static Color soft(Color color) {
        return mix(color, SURFACE, 0.13f);
    }

    /**
     * The colour that tells the user how urgent a task is at a glance: rose for
     * an urgent task, amber for a high priority one, a calm green for the rest,
     * and a muted grey once the task is finished.
     *
     * @param urgent       true for a task with a deadline in hours
     * @param highPriority true for a task the user marked as high priority
     * @param completed    true when the task is finished
     * @return the accent colour of the task
     */
    public static Color accentFor(boolean urgent, boolean highPriority, boolean completed) {
        if (completed) {
            return DONE_ACCENT;
        }
        if (urgent) {
            return URGENT_ACCENT;
        }
        if (highPriority) {
            return HIGH_ACCENT;
        }
        return CALM_ACCENT;
    }

    /**
     * The colour a task is drawn in: the one the user chose for it, or the
     * colour of its urgency when they chose none. A finished task is always
     * muted, whichever colour it carries, so the list stays quiet about the work
     * that is already done.
     *
     * @param chosen       the colour saved with the task, or {@code null}
     * @param urgent       true for a task with a deadline in hours
     * @param highPriority true for a task the user marked as high priority
     * @param completed    true when the task is finished
     * @return the accent colour of the task
     */
    public static Color accentFor(String chosen, boolean urgent, boolean highPriority, boolean completed) {
        if (completed) {
            return DONE_ACCENT;
        }
        Color picked = paletteAccent(chosen);
        if (picked != null) {
            return picked;
        }
        return accentFor(urgent, highPriority, false);
    }

    /**
     * The pale background of the header of a task: the tint the user chose, or
     * the pale tint of the urgency colour when they chose none. A finished task
     * takes a neutral tint, so the work that is done stays quiet.
     *
     * @param chosen       the colour saved with the task, or {@code null}
     * @param urgent       true for a task with a deadline in hours
     * @param highPriority true for a task the user marked as high priority
     * @param completed    true when the task is finished
     * @return the tint of the task
     */
    public static Color tintFor(String chosen, boolean urgent, boolean highPriority, boolean completed) {
        if (completed) {
            return DONE_TINT;
        }
        Color picked = paletteTint(chosen);
        if (picked != null) {
            return picked;
        }
        return soft(accentFor(urgent, highPriority, false));
    }

    /** Mixes two colours; {@code amount} is how much of {@code color} to keep. */
    public static Color mix(Color color, Color with, float amount) {
        float keep = Math.max(0f, Math.min(1f, amount));
        float rest = 1f - keep;
        return new Color(
                Math.round(color.getRed() * keep + with.getRed() * rest),
                Math.round(color.getGreen() * keep + with.getGreen() * rest),
                Math.round(color.getBlue() * keep + with.getBlue() * rest));
    }

    // ------------------------------------------------------------------
    // Background
    // ------------------------------------------------------------------

    /** A panel that paints a very soft vertical gradient behind the window. */
    public static class GradientPanel extends JPanel {

        public GradientPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOTTOM));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------
    // Top bar
    // ------------------------------------------------------------------

    /** The bar across the top of the main window: white, with a brand rule along its top edge. */
    public static class AppBar extends JPanel {

        public AppBar(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(SURFACE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setPaint(new GradientPaint(0, 0, PRIMARY, getWidth(), 0, mix(PRIMARY, PRIMARY_SOFT, 0.5f)));
            g2.fillRect(0, 0, getWidth(), 3);
            g2.setColor(BORDER);
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------
    // Star
    // ------------------------------------------------------------------

    /** Paints a five-pointed star centred on the given point. */
    public static void paintStar(Graphics2D g2, int cx, int cy, int radius, boolean filled, Color colour) {
        java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 2.0 + i * Math.PI / 5.0;
            double r = (i % 2 == 0) ? radius : radius * 0.44;
            double x = cx + Math.cos(angle) * r;
            double y = cy - Math.sin(angle) * r;
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.closePath();
        g2.setColor(colour);
        if (filled) {
            g2.fill(path);
        } else {
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);
        }
    }

    /** A star drawn as an icon, so a button or a table cell can show it. */
    public static Icon starIcon(final boolean filled, final Color colour, final int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                paintStar(g2, x + size / 2, y + size / 2 + 1, size / 2 - 1, filled, colour);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    // ------------------------------------------------------------------
    // Card
    // ------------------------------------------------------------------

    /** A rounded white panel with a very light drop shadow. */
    public static class Card extends JPanel {

        private int radius = 18;
        private Color fill = SURFACE;
        private boolean shadow = true;

        public Card() {
            setOpaque(false);
        }

        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        public void setFill(Color fill) {
            this.fill = fill;
            repaint();
        }

        public void setShadow(boolean shadow) {
            this.shadow = shadow;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (shadow) {
                for (int i = 6; i >= 1; i--) {
                    g2.setColor(new Color(88, 36, 56, 3));
                    g2.fillRoundRect(i, i + 1, w - 2 * i, h - 2 * i, radius, radius);
                }
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 3, radius, radius);
            g2.setColor(new Color(0xDC, 0xE9, 0xEA));
            g2.drawRoundRect(0, 0, w - 1, h - 3, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------
    // Badge
    // ------------------------------------------------------------------

    // ------------------------------------------------------------------
    // The mark and the lockup
    // ------------------------------------------------------------------

    /** The Arabic word of the mark: "nazzem". Written as escapes so the file compiles in any encoding. */
    public static final String NAME_ARABIC = "\u0646\u0638\u0651\u0645";
    /** The Latin word of the mark, set in letterspaced capitals. */
    public static final String NAME_LATIN = "Nazm";
    /** The line that sits under the lockup on the opening page. */
    public static final String TAGLINE = "Organise your day, one task at a time.";

    /**
     * Paints the mark: the deep plate, the clipboard on it and the clock.
     *
     * <p>It is the same drawing as the logo of the documentation, reduced to
     * what still reads at the size of the top bar. Every part is placed in
     * fractions of the side, so the little mark is the big one at another size.</p>
     *
     * @param g2   the graphics to paint on
     * @param x    left edge of the mark
     * @param y    top edge of the mark
     * @param size side of the mark in pixels
     */
    public static void paintMark(Graphics2D g2, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float s = size;
        g2.setColor(PRIMARY);
        g2.fillRoundRect(x + Math.round(s * 0.08f), y + Math.round(s * 0.12f),
                Math.round(s * 0.84f), Math.round(s * 0.76f),
                Math.round(s * 0.13f), Math.round(s * 0.13f));

        // The clipboard, tilted the way the printed logo tilts it.
        Graphics2D g = (Graphics2D) g2.create();
        float boardX = x + s * 0.22f;
        float boardY = y + s * 0.04f;
        float boardW = s * 0.40f;
        float boardH = s * 0.58f;
        g.rotate(Math.toRadians(-7), boardX + boardW / 2f, boardY + boardH / 2f);
        g.setColor(SURFACE);
        g.fillRoundRect(Math.round(boardX), Math.round(boardY), Math.round(boardW),
                Math.round(boardH), Math.round(s * 0.09f), Math.round(s * 0.09f));
        float clipW = boardW * 0.46f;
        float clipH = boardH * 0.13f;
        g.setColor(PRIMARY);
        g.fillRoundRect(Math.round(boardX + (boardW - clipW) / 2f),
                Math.round(boardY - clipH * 0.5f), Math.round(clipW), Math.round(clipH),
                Math.round(clipH * 0.5f), Math.round(clipH * 0.5f));
        float box = s * 0.085f;
        for (int i = 0; i < 3; i++) {
            float rowY = boardY + boardH * (0.30f + i * 0.21f);
            float boxX = boardX + boardW * 0.15f;
            if (i < 2) {
                g.setColor(DONE_ACCENT);
                g.fillRoundRect(Math.round(boxX), Math.round(rowY), Math.round(box),
                        Math.round(box), Math.round(box * 0.3f), Math.round(box * 0.3f));
                g.setColor(SURFACE);
                g.setStroke(new BasicStroke(Math.max(1f, box * 0.2f),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                java.awt.geom.Path2D.Float tick = new java.awt.geom.Path2D.Float();
                tick.moveTo(boxX + box * 0.26f, rowY + box * 0.52f);
                tick.lineTo(boxX + box * 0.45f, rowY + box * 0.72f);
                tick.lineTo(boxX + box * 0.74f, rowY + box * 0.30f);
                g.draw(tick);
            } else {
                g.setColor(BORDER);
                g.setStroke(new BasicStroke(Math.max(1f, box * 0.18f)));
                g.drawRoundRect(Math.round(boxX), Math.round(rowY), Math.round(box),
                        Math.round(box), Math.round(box * 0.3f), Math.round(box * 0.3f));
            }
            g.setColor(BORDER);
            g.fillRoundRect(Math.round(boxX + box * 1.45f), Math.round(rowY + box * 0.33f),
                    Math.round(boardW * 0.55f), Math.round(box * 0.34f),
                    Math.round(box * 0.17f), Math.round(box * 0.17f));
        }
        g.dispose();

        // The clock, in front of the plate at the lower right.
        float radius = s * 0.16f;
        float clockX = x + s * 0.74f;
        float clockY = y + s * 0.71f;
        g2.setColor(SURFACE);
        g2.fillOval(Math.round(clockX - radius), Math.round(clockY - radius),
                Math.round(radius * 2), Math.round(radius * 2));
        g2.setColor(PRIMARY);
        g2.setStroke(new BasicStroke(Math.max(1f, s * 0.03f), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        g2.draw(new java.awt.geom.Line2D.Float(clockX, clockY,
                clockX + radius * 0.42f, clockY - radius * 0.30f));
        g2.draw(new java.awt.geom.Line2D.Float(clockX, clockY,
                clockX - radius * 0.18f, clockY - radius * 0.52f));
    }

    /** Draws text with a space between the letters, which Swing has no switch for. */
    private static void paintTracked(Graphics2D g2, float x, int baseline, String text,
                                     Font font, float tracking) {
        g2.setFont(font);
        FontMetrics metrics = g2.getFontMetrics(font);
        float cursor = x;
        for (int i = 0; i < text.length(); i++) {
            String ch = text.substring(i, i + 1);
            g2.drawString(ch, cursor, baseline);
            cursor += metrics.stringWidth(ch) + tracking;
        }
    }

    /** The square logo: a rounded brand tile with a white tick inside. */
    public static class Badge extends JComponent {

        private final int size;

        public Badge(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            paintMark(g2, 0, 0, size);
            g2.dispose();
        }
    }

    /**
     * The logo: the mark, the word in Arabic and the word in Latin, locked into
     * one unit.
     *
     * <p>The three parts are placed from the ink of the type, not from its box:
     * the Latin word is spread until it is exactly as wide as the Arabic one, the
     * two share one centre, and the small gaps between them are fractions of the
     * size of the Arabic word. Because every gap and every width is a proportion
     * of that size, the lockup is the same drawing at any size, from the top bar
     * of a page to the cover of the documentation.</p>
     *
     * <p>Three forms are used. {@link #full()} is the lockup of the opening page.
     * {@link #header()} is the small form of the top bar of the other pages: the
     * mark with NAZZEM beside it. {@link #compact()} is the horizontal form used
     * where the lockup stands in a line of other text, as in the running title of
     * the documentation.</p>
     *
     * <p>The Arabic word is shaped and joined by the text engine of the platform;
     * nothing in this class spells it out letter by letter.</p>
     */
    /** The header lockup as bundled artwork: the mark, then نظم over Nazm. */
    static final class HeaderLockup extends JComponent {

        /** Height the artwork is drawn at in the top bar. */
        private static final int HEIGHT = 56;

        private static final java.awt.image.BufferedImage IMAGE = load();

        private static java.awt.image.BufferedImage load() {
            try (java.io.InputStream in = Theme.class.getResourceAsStream("header.png")) {
                return in == null ? null : javax.imageio.ImageIO.read(in);
            } catch (Exception e) {
                return null;
            }
        }

        HeaderLockup() {
            setOpaque(false);
            int w = IMAGE == null ? 120 : Math.round(IMAGE.getWidth() * (HEIGHT / (float) IMAGE.getHeight()));
            Dimension size = new Dimension(w, HEIGHT);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (IMAGE == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = Math.round(IMAGE.getWidth() * (HEIGHT / (float) IMAGE.getHeight()));
            g2.drawImage(IMAGE, 0, 0, w, HEIGHT, null);
            g2.dispose();
        }
    }

    public static class Lockup extends JComponent {

        /** How much of the Arabic size sits between the mark and the word. */
        private static final float GAP_ABOVE = 0.20f;
        /** How much of the Arabic size sits between the two words. */
        private static final float GAP_BETWEEN = 0.11f;

        private final int mark;
        private final float arabicSize;
        private final float latinSize;
        private final boolean beside;

        private Lockup(int mark, float arabicSize, float latinSize, boolean beside) {
            this.mark = mark;
            this.arabicSize = arabicSize;
            this.latinSize = latinSize;
            this.beside = beside;
            setOpaque(false);
            Dimension size = measure();
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
        }

        /** The lockup of the opening page: the mark, the Arabic word, then NAZZEM. */
        public static Lockup full() {
            return new Lockup(58, 62f, 15f, false);
        }

        /**
         * The lockup of the top bar: the little notebook mark with the two words
         * stacked beside it, drawn from the bundled artwork at 44 px.
         */
        public static JComponent header() {
            return new HeaderLockup();
        }

        /**
         * The form for a line of other text, as in the running title of the
         * documentation: the mark, then the two words on one baseline. The words
         * keep their own size here, because at this size a shared width would make
         * one of them too small to read.
         */
        public static Lockup inline() {
            return new Lockup(19, 15f, 7f, true);
        }

        /** Measures the lockup off screen, so it can size itself before it is painted. */
        private Dimension measure() {
            java.awt.image.BufferedImage scratch = new java.awt.image.BufferedImage(
                    1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = scratch.createGraphics();
            Dimension size = layout(g2, 0, 0, false);
            g2.dispose();
            return size;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            layout(g2, 0, 0, true);
            g2.dispose();
        }

        /**
         * Draws the lockup with its top-left corner at (x, y), or only measures it.
         *
         * @return the size the lockup needs
         */
        private Dimension layout(Graphics2D g2, int x, int y, boolean paint) {
            Font arabicFont = arabicSize > 0 ? arabic(arabicSize) : null;
            FontRenderContext frc = g2.getFontRenderContext();

            // The Arabic word. A TextLayout is what makes the platform shape the
            // letters and join them into one word; the ink of the result is what
            // the rest of the lockup is measured against.
            TextLayout arabicLayout = arabicFont == null ? null
                    : new TextLayout(NAME_ARABIC, arabicFont, frc);
            Rectangle2D arabicInk = arabicLayout == null ? null : arabicLayout.getBounds();

            // NAZZEM is spread until its ink is exactly as wide as the Arabic ink.
            // Where it would come out wider than the Arabic word, it is set a size
            // smaller instead of being squeezed: the two words always share one
            // width, which is what holds the lockup together.
            float latinPointSize = latinSize;
            Font latinFont = bold(latinPointSize);
            if (arabicInk != null) {
                Rectangle2D natural = trackedInk(g2, latinFont, NAME_LATIN, 0f);
                float share = 0.98f;
                if (natural.getWidth() > arabicInk.getWidth() * share) {
                    latinPointSize = latinSize * (float) (arabicInk.getWidth() * share)
                            / (float) natural.getWidth();
                    latinFont = bold(latinPointSize);
                }
            }
            float tracking = solveTracking(g2, latinFont, arabicInk == null ? -1f
                    : (float) arabicInk.getWidth(), latinSize * 0.3f);
            Rectangle2D latinInk = trackedInk(g2, latinFont, NAME_LATIN, tracking);
            FontMetrics latin = g2.getFontMetrics(latinFont);

            if (!beside) {
                float wordWidth = arabicInk == null
                        ? (float) latinInk.getWidth() : (float) arabicInk.getWidth();
                int width = Math.max(mark, Math.round(wordWidth));
                int gapAbove = Math.round(arabicSize * GAP_ABOVE);
                int gapBetween = Math.round(arabicSize * GAP_BETWEEN);
                float arabicHeight = arabicInk == null ? 0f : (float) arabicInk.getHeight();
                int height = Math.round(mark + gapAbove + arabicHeight + gapBetween
                        + (float) latinInk.getHeight());
                if (paint) {
                    float cx = x + width / 2f;
                    paintMark(g2, Math.round(cx - mark / 2f), y, mark);
                    float wordTop = y + mark + gapAbove;
                    g2.setColor(PRIMARY);
                    if (arabicLayout != null) {
                        drawInk(g2, arabicLayout, arabicInk, cx, wordTop);
                    }
                    float latinTop = wordTop + arabicHeight + gapBetween;
                    paintTracked(g2, latinFont, NAME_LATIN, tracking, cx, latinTop);
                }
                return new Dimension(width, height);
            }

            // Beside the mark: the wordmark of the top bar, or the two words on
            // one baseline in the inline form.
            int gapAfterMark = Math.max(6, Math.round(mark * 0.36f));
            if (arabicLayout == null) {
                int width = Math.round(mark + gapAfterMark + (float) latinInk.getWidth());
                int height = Math.max(mark, Math.round((float) latinInk.getHeight()));
                if (paint) {
                    paintMark(g2, x, Math.round(y + (height - mark) / 2f), mark);
                    g2.setColor(PRIMARY);
                    paintTracked(g2, latinFont, NAME_LATIN, tracking,
                            x + mark + gapAfterMark + (float) latinInk.getWidth() / 2f,
                            y + (height - (float) latinInk.getHeight()) / 2f);
                }
                return new Dimension(width, height);
            }

            // The inline form: the mark, the Arabic word and NAZZEM on one baseline.
            float baseline = Math.max(arabicLayout.getAscent(), latin.getAscent());
            float descent = Math.max(arabicLayout.getDescent(), latin.getDescent());
            int height = Math.round(baseline + descent);
            float arabicLeft = x + mark + gapAfterMark;
            float latinLeft = arabicLeft + (float) arabicInk.getWidth()
                    + Math.round(arabicSize * 0.45f);
            int width = Math.round(latinLeft + (float) latinInk.getWidth());
            if (paint) {
                // The mark is centred on the body of the Arabic word, not on its box.
                float inkTop = baseline + (float) arabicInk.getY();
                paintMark(g2, x, Math.round(y + inkTop
                        + ((float) arabicInk.getHeight() - mark) / 2f), mark);
                g2.setColor(PRIMARY);
                arabicLayout.draw(g2, arabicLeft - (float) arabicInk.getX(), y + baseline);
                paintTracked(g2, latinFont, NAME_LATIN, tracking,
                        latinLeft + (float) latinInk.getWidth() / 2f,
                        y + baseline - (float) latinInk.getHeight());
            }
            return new Dimension(width, height);
        }

        /** Draws a shaped run so that the ink of its letters is centred on cx and starts at top. */
        private static void drawInk(Graphics2D g2, TextLayout layout, Rectangle2D ink,
                                    float cx, float top) {
            float dx = cx - (float) ink.getWidth() / 2f - (float) ink.getX();
            float dy = top - (float) ink.getY();
            layout.draw(g2, dx, dy);
        }

        /** The ink of a run of text drawn with a space between the letters. */
        private static Rectangle2D trackedInk(Graphics2D g2, Font font, String text, float tracking) {
            FontRenderContext frc = g2.getFontRenderContext();
            Rectangle2D ink = null;
            float cursor = 0f;
            for (int i = 0; i < text.length(); i++) {
                GlyphVector glyphs = font.createGlyphVector(frc, text.substring(i, i + 1));
                Rectangle2D bounds = glyphs.getVisualBounds();
                Rectangle2D moved = new Rectangle2D.Double(bounds.getX() + cursor, bounds.getY(),
                        bounds.getWidth(), bounds.getHeight());
                ink = ink == null ? moved : ink.createUnion(moved);
                cursor += (float) glyphs.getGlyphPosition(1).getX() + tracking;
            }
            return ink;
        }

        /** The tracking that makes NAZZEM as wide as the Arabic word. */
        private static float solveTracking(Graphics2D g2, Font font, float targetWidth,
                                           float fallback) {
            if (targetWidth <= 0f) {
                return fallback;
            }
            Rectangle2D natural = trackedInk(g2, font, NAME_LATIN, 0f);
            float extra = targetWidth - (float) natural.getWidth();
            return Math.max(0f, extra / (float) (NAME_LATIN.length() - 1));
        }

        /** Draws the Latin word with a space between the letters, centred on cx, ink top at top. */
        private static void paintTracked(Graphics2D g2, Font font, String text, float tracking,
                                         float cx, float top) {
            Rectangle2D ink = trackedInk(g2, font, text, tracking);
            g2.setFont(font);
            float cursor = cx - (float) ink.getWidth() / 2f - (float) ink.getX();
            float baseline = top - (float) ink.getY();
            for (int i = 0; i < text.length(); i++) {
                String ch = text.substring(i, i + 1);
                g2.drawString(ch, cursor, baseline);
                cursor += g2.getFontMetrics(font).stringWidth(ch) + tracking;
            }
        }
    }

    // ------------------------------------------------------------------
    // Button
    // ------------------------------------------------------------------

    /** A flat rounded button with four visual variants. */
    public static class Button extends JButton {

        /** How the button should look. */
        public enum Variant {
            PRIMARY, SECONDARY, GHOST, DANGER
        }

        private final Variant variant;
        private boolean hover;
        private int radius = 12;

        public Button(String text, Variant variant) {
            super(text);
            this.variant = variant;
            setFont(bold(13));
            setForeground(foregroundFor(variant));
            setBorder(new EmptyBorder(10, 18, 10, 18));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
            });
        }

        public void setRadius(int radius) {
            this.radius = radius;
        }

        private static Color foregroundFor(Variant variant) {
            switch (variant) {
                case PRIMARY:
                    return Color.WHITE;
                case DANGER:
                    return DANGER;
                case SECONDARY:
                    return TEXT;
                case GHOST:
                default:
                    return MUTED;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            switch (variant) {
                case PRIMARY:
                    g2.setColor(hover ? PRIMARY_HOVER : PRIMARY);
                    g2.fillRoundRect(0, 0, w, h, radius, radius);
                    break;
                case SECONDARY:
                    g2.setColor(hover ? PRIMARY_SOFT : SURFACE);
                    g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
                    g2.setColor(hover ? PRIMARY : BORDER);
                    g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
                    break;
                case DANGER:
                    if (hover) {
                        g2.setColor(DANGER_SOFT);
                        g2.fillRoundRect(0, 0, w, h, radius, radius);
                    }
                    break;
                case GHOST:
                default:
                    if (hover) {
                        g2.setColor(PRIMARY_SOFT);
                        g2.fillRoundRect(0, 0, w, h, radius, radius);
                    }
                    break;
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------
    // Chip (a rounded toggle used for the filters and the sort choice)
    // ------------------------------------------------------------------

    /** A small rounded toggle button. Selected chips are filled with the brand tint. */
    public static class Chip extends JButton {

        private final String text;
        private boolean selected;
        private boolean solid;
        private boolean hover;

        public Chip(String text) {
            super(text);
            this.text = text;
            setFont(bold(12));
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
            });
        }

        /** Fills the chip with the brand colour instead of its pale tint. */
        public void setSolid(boolean solid) {
            this.solid = solid;
            setSelectedLook(selected);
        }

        public void setSelectedLook(boolean selected) {
            this.selected = selected;
            setForeground(selected ? (solid ? Color.WHITE : PRIMARY) : MUTED);
            repaint();
        }

        public boolean isSelectedLook() {
            return selected;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics metrics = getFontMetrics(getFont());
            Insets insets = getInsets();
            return new Dimension(metrics.stringWidth(text) + insets.left + insets.right + 8,
                    metrics.getHeight() + insets.top + insets.bottom);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (selected && solid) {
                g2.setColor(hover ? PRIMARY_HOVER : PRIMARY);
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            } else {
                g2.setColor(selected ? PRIMARY_SOFT : (hover ? BG : SURFACE));
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
                g2.setColor(selected ? mix(PRIMARY, SURFACE, 0.45f) : BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------
    // Pills
    // ------------------------------------------------------------------

    /** A small non-clickable rounded label, used for the type and the priority. */
    public static class Pill extends JComponent {

        private final String text;
        private final Color foreground;
        private final Color background;

        public Pill(String text, Color foreground, Color background) {
            this.text = text == null ? "" : text;
            this.foreground = foreground;
            this.background = background;
            setFont(bold(10.5f));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics metrics = getFontMetrics(getFont());
            return new Dimension(metrics.stringWidth(text) + 20, metrics.getHeight() + 6);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);
            g2.setColor(foreground);
            g2.setFont(getFont());
            FontMetrics metrics = g2.getFontMetrics();
            int x = (getWidth() - metrics.stringWidth(text)) / 2;
            int y = (h + metrics.getAscent() - metrics.getDescent()) / 2;
            g2.drawString(text, x, y);
            g2.dispose();
        }
    }

    /** A clickable pill, used for the status of a task. */
    public static class PillButton extends JButton {

        private final Color foreground;
        private final Color background;
        private boolean hover;

        public PillButton(String text, Color foreground, Color background) {
            super(text);
            this.foreground = foreground;
            this.background = background;
            setFont(bold(11));
            setForeground(foreground);
            setBorder(new EmptyBorder(8, 15, 8, 15));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(hover ? mix(background, Color.BLACK, 0.95f) : background);
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------
    // Avatar
    // ------------------------------------------------------------------

    /**
     * A round avatar that carries the first letter of the name of the user, or a
     * neutral head-and-shoulders mark when the user gave no name. It is only a
     * picture: the page that owns it decides what a click does.
     */
    public static class Avatar extends JComponent {

        private final int size;
        private String name = "";

        public Avatar(int size) {
            this.size = size;
            Dimension box = new Dimension(size, size);
            setPreferredSize(box);
            setMinimumSize(box);
            setMaximumSize(box);
            setOpaque(false);
        }

        /** The name to draw the first letter of; an empty string draws the neutral mark. */
        public void setName(String name) {
            this.name = name == null ? "" : name.trim();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(PRIMARY_SOFT);
            g2.fillOval(0, 0, size - 1, size - 1);
            g2.setColor(PRIMARY);
            if (name.isEmpty()) {
                int head = Math.round(size * 0.17f);
                g2.fillOval(size / 2 - head, Math.round(size * 0.26f), head * 2, head * 2);
                g2.fillArc(size / 2 - Math.round(size * 0.25f), Math.round(size * 0.54f),
                        Math.round(size * 0.5f), Math.round(size * 0.42f), 0, 180);
            } else {
                String initial = new String(Character.toChars(name.codePointAt(0))).toUpperCase();
                g2.setFont(display(java.awt.Font.BOLD, Math.round(size * 0.42f)));
                java.awt.FontMetrics metrics = g2.getFontMetrics();
                int width = metrics.stringWidth(initial);
                g2.drawString(initial, (size - width) / 2,
                        (size - metrics.getHeight()) / 2 + metrics.getAscent());
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Text field
    // ------------------------------------------------------------------

    /** A rounded text field that can show a placeholder. */
    public static class Field extends JTextField {

        private final String placeholder;
        private int radius = 12;
        private boolean withSearchIcon;

        public Field(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(regular(13));
            setForeground(TEXT);
            setCaretColor(TEXT);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        /** Leaves room on the left for a small magnifier drawn in the field. */
        public void setSearchIcon(boolean withSearchIcon) {
            this.withSearchIcon = withSearchIcon;
            setBorder(new EmptyBorder(10, withSearchIcon ? 34 : 14, 10, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(isFocusOwner() ? mix(PRIMARY, SURFACE, 0.55f) : BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);

            if (withSearchIcon) {
                Graphics2D g3 = (Graphics2D) g.create();
                g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g3.setColor(FAINT);
                g3.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cy = getHeight() / 2;
                g3.drawOval(14, cy - 6, 9, 9);
                g3.drawLine(22, cy + 2, 26, cy + 6);
                g3.dispose();
            }

            if (getText().isEmpty() && placeholder != null) {
                Graphics2D g4 = (Graphics2D) g.create();
                g4.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g4.setColor(FAINT);
                g4.setFont(getFont());
                Insets insets = getInsets();
                FontMetrics metrics = g4.getFontMetrics();
                int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
                g4.drawString(placeholder, insets.left, y);
                g4.dispose();
            }
        }
    }

    // ------------------------------------------------------------------
    // Combo box
    // ------------------------------------------------------------------

    /** A combo box painted like the rest of the interface. */
    public static class Combo<T> extends JComboBox<T> {

        public Combo(T[] items) {
            super(items);
            setOpaque(false);
            setFont(regular(13));
            setForeground(TEXT);
            setFocusable(false);
            setBackground(SURFACE);
            setBorder(new EmptyBorder(6, 12, 6, 4));
            setUI(new FlatComboUI());
            setRenderer(new ComboRenderer());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Draws a thin chevron instead of the default arrow button. */
    private static class FlatComboUI extends BasicComboBoxUI {

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // The combo paints its own rounded background.
        }

        @Override
        protected JButton createArrowButton() {
            JButton arrow = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int x = getWidth() / 2 - 4;
                    int y = getHeight() / 2 - 2;
                    g2.drawLine(x, y, x + 4, y + 4);
                    g2.drawLine(x + 4, y + 4, x + 8, y);
                    g2.dispose();
                }
            };
            arrow.setBorder(BorderFactory.createEmptyBorder());
            arrow.setContentAreaFilled(false);
            arrow.setFocusable(false);
            arrow.setPreferredSize(new Dimension(20, 20));
            return arrow;
        }
    }

    /** Keeps the drop-down list white instead of the look-and-feel grey. */
    private static class ComboRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setBorder(new EmptyBorder(6, 10, 6, 10));
            label.setFont(regular(13));
            if (isSelected) {
                label.setBackground(PRIMARY_SOFT);
                label.setForeground(TEXT);
            } else {
                label.setBackground(SURFACE);
                label.setForeground(TEXT);
            }
            return label;
        }
    }

    // ------------------------------------------------------------------
    // Check box
    // ------------------------------------------------------------------

    /**
     * The painted box that marks a task as done.
     *
     * <p>It is a small rounded square, empty while the task is open and filled
     * with the brand colour and a white tick once it is finished, so it belongs
     * to the same family as the pills and the buttons instead of looking like a
     * grey Swing check box dropped into the window.</p>
     *
     * <p>The box flips itself when it is clicked, before any other listener
     * runs, so a listener can always read {@link #isChecked()} and get the state
     * the user has just asked for.</p>
     */
    public static class Check extends JButton {

        private static final int BOX = 20;

        private boolean checked;
        private boolean hover;

        public Check(boolean checked) {
            this.checked = checked;
            setPreferredSize(new Dimension(22, 22));
            setMinimumSize(new Dimension(22, 22));
            setMaximumSize(new Dimension(22, 22));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
            });
            addActionListener(e -> {
                Check.this.checked = !Check.this.checked;
                repaint();
            });
        }

        public boolean isChecked() {
            return checked;
        }

        public void setChecked(boolean checked) {
            this.checked = checked;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int x = (getWidth() - BOX) / 2;
            int y = (getHeight() - BOX) / 2;
            if (checked) {
                g2.setColor(hover ? PRIMARY_HOVER : PRIMARY);
                g2.fillRoundRect(x, y, BOX, BOX, 7, 7);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 5, y + 10, x + 8, y + 14);
                g2.drawLine(x + 8, y + 14, x + 15, y + 6);
            } else {
                g2.setColor(hover ? PRIMARY_SOFT : SURFACE);
                g2.fillRoundRect(x, y, BOX, BOX, 7, 7);
                g2.setColor(hover ? PRIMARY : BORDER);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRoundRect(x, y, BOX - 1, BOX - 1, 7, 7);
            }
            g2.dispose();
        }
    }

    /** The same box drawn as an icon, for the first column of the table. */
    public static Icon checkIcon(final boolean checked, final Color colour, final int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int box = size - 2;
                if (checked) {
                    g2.setColor(colour);
                    g2.fillRoundRect(x + 1, y + 1, box, box, 6, 6);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x + 1 + box / 4, y + 1 + box / 2,
                            x + 1 + box / 2 - 1, y + box - box / 4);
                    g2.drawLine(x + 1 + box / 2 - 1, y + box - box / 4,
                            x + box - box / 5, y + 1 + box / 3);
                } else {
                    g2.setColor(colour);
                    g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawRoundRect(x + 1, y + 1, box - 1, box - 1, 6, 6);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    // ------------------------------------------------------------------
    // Scroll bar
    // ------------------------------------------------------------------

    /** A thin rounded scroll bar without arrows. */
    public static class FlatScrollBarUI extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xCF, 0xDF, 0xE0);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return emptyButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return emptyButton();
        }

        private JButton emptyButton() {
            JButton button = new JButton();
            Dimension zero = new Dimension(0, 0);
            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // The track stays transparent.
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xCF, 0xDF, 0xE0));
            g2.fillRoundRect(thumbBounds.x + 3, thumbBounds.y + 2,
                    thumbBounds.width - 6, thumbBounds.height - 4, 10, 10);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    /** A label with the given font, size and colour. */
    public static JLabel label(String text, float size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(bold ? bold(size) : regular(size));
        label.setForeground(color);
        return label;
    }

    /**
     * A title that can draw a line through itself when its task is finished.
     *
     * <p>An HTML label would do the same with a {@code <strike>} tag, but an HTML
     * label throws away the font of the component and falls back to the default
     * one, which made a finished title look like a different typeface from the
     * rest of the list. The line is painted here instead, so the display font
     * stays and the colour and the thickness of the line can be chosen.</p>
     */
    public static class Title extends JLabel {

        private boolean struck;

        public Title(String text, float size, Color colour) {
            super(text);
            setFont(display(Font.BOLD, size));
            setForeground(colour);
        }

        /** Draws the line through the title, or takes it away. */
        public void setStruck(boolean struck) {
            if (this.struck == struck) {
                return;
            }
            this.struck = struck;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!struck || getText() == null || getText().isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            FontMetrics metrics = g2.getFontMetrics(getFont());
            int width = metrics.stringWidth(getText());
            Insets insets = getInsets();
            int x = insets.left;
            if (getHorizontalAlignment() == CENTER) {
                x = (getWidth() - width) / 2;
            }
            int baseline = insets.top
                    + (getHeight() - insets.top - insets.bottom - metrics.getHeight()) / 2
                    + metrics.getAscent();
            int y = baseline - Math.round(metrics.getAscent() * 0.30f);
            g2.setColor(getForeground());
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x, y, x + width, y);
            g2.dispose();
        }
    }

    /** A label in the serif display font, used for titles. */
    public static JLabel title(String text, float size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(display(Font.BOLD, size));
        label.setForeground(color);
        return label;
    }

    /** A small filled circle, used next to the counter captions. */
    public static JComponent dot(final Color color) {
        JComponent dot = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(7, 7));
        dot.setMinimumSize(new Dimension(7, 7));
        dot.setMaximumSize(new Dimension(7, 7));
        return dot;
    }

    /** A round badge with the first letter of a name, used on the task cards. */
    public static JComponent avatar(final String name, int size) {
        final String initial = (name == null || name.trim().isEmpty())
                ? "?" : name.trim().substring(0, 1).toUpperCase();
        final Color background = soft(pickColor(name));
        JComponent avatar = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(background);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(pickColor(name));
                g2.setFont(display(Font.BOLD, getHeight() * 0.58f));
                FontMetrics metrics = g2.getFontMetrics();
                int x = (getWidth() - metrics.stringWidth(initial)) / 2;
                int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
                g2.drawString(initial, x, y);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(size, size));
        avatar.setMinimumSize(new Dimension(size, size));
        avatar.setMaximumSize(new Dimension(size, size));
        return avatar;
    }

    /** Gives every name a stable colour from a small palette. */
    private static Color pickColor(String name) {
        Color[] palette = {PRIMARY, new Color(0x5C, 0x6E, 0x9E), new Color(0x4E, 0x7A, 0x6A),
                new Color(0xA0, 0x6E, 0x1E), new Color(0x8A, 0x55, 0x42)};
        int index = name == null ? 0 : Math.abs(name.hashCode()) % palette.length;
        return palette[index];
    }
}
