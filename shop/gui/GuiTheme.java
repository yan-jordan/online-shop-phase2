package shop.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.table.JTableHeader;

public final class GuiTheme {
    public enum Mode {
        LIGHT, DARK
    }

    public enum ButtonStyle {
        PRIMARY, SECONDARY, DANGER, GHOST, QUIET
    }

    public enum IconKind {
        CATALOG, CART, ORDERS, ADDRESS, PROFILE, ADMIN, ORDERS_ALL
    }

    private static final Preferences PREFS = Preferences.userRoot().node("shop/gui");
    private static final String PREF_MODE = "themeMode";
    private static final List<Runnable> LISTENERS = new ArrayList<>();
    private static Mode mode = loadMode();

    public static final int SPACE_XS = 4;
    public static final int SPACE_SM = 8;
    public static final int SPACE_MD = 16;
    public static final int SPACE_LG = 24;
    public static final int SPACE_XL = 32;
    public static final int RADIUS = 10;
    public static final int RADIUS_SM = 8;

    public static final Font DISPLAY = new Font("Tahoma", Font.BOLD, 28);
    public static final Font TITLE = new Font("Tahoma", Font.BOLD, 18);
    public static final Font HEADING = new Font("Tahoma", Font.BOLD, 15);
    public static final Font BODY = new Font("Tahoma", Font.PLAIN, 13);
    public static final Font SMALL = new Font("Tahoma", Font.PLAIN, 12);
    public static final Font BUTTON = new Font("Tahoma", Font.BOLD, 13);
    public static final Font PRICE = new Font("Tahoma", Font.BOLD, 18);
    public static final Font WORDMARK = new Font("Tahoma", Font.BOLD, 15);

    private GuiTheme() {
    }

    public static Mode mode() {
        return mode;
    }

    public static boolean isDark() {
        return mode == Mode.DARK;
    }

    public static void toggleMode() {
        setMode(isDark() ? Mode.LIGHT : Mode.DARK);
    }

    public static void setMode(Mode next) {
        if (next == null) {
            return;
        }
        mode = next;
        PREFS.put(PREF_MODE, mode.name());
        applyUiDefaults();
        for (Runnable listener : List.copyOf(LISTENERS)) {
            listener.run();
        }
    }

    public static void addThemeListener(Runnable listener) {
        LISTENERS.add(listener);
    }

    private static Mode loadMode() {
        try {
            return Mode.valueOf(PREFS.get(PREF_MODE, Mode.DARK.name()));
        } catch (RuntimeException exception) {
            return Mode.DARK;
        }
    }

    public static Color canvas() {
        return isDark() ? new Color(0x0E1117) : new Color(0xF3EFE8);
    }

    public static Color chrome() {
        return isDark() ? new Color(0x131923) : new Color(0xFFFCF8);
    }

    public static Color surface() {
        return isDark() ? new Color(0x19212D) : Color.WHITE;
    }

    public static Color surfaceRaised() {
        return isDark() ? new Color(0x1F2836) : new Color(0xFAF7F2);
    }

    public static Color border() {
        return isDark() ? new Color(0x2B3647) : new Color(0xE4DDD3);
    }

    public static Color text() {
        return isDark() ? new Color(0xF2F5FA) : new Color(0x171513);
    }

    public static Color muted() {
        return isDark() ? new Color(0xABB7C9) : new Color(0x6B645C);
    }

    public static Color accent() {
        return isDark() ? new Color(0x7AA7FF) : new Color(0x1D4ED8);
    }

    public static Color accentSoft() {
        return isDark() ? new Color(0x1A2740) : new Color(0xE8EEFB);
    }

    public static Color onAccent() {
        return isDark() ? new Color(0x0E1117) : Color.WHITE;
    }

    public static Color danger() {
        return isDark() ? new Color(0xF08080) : new Color(0xB91C1C);
    }

    public static Color dangerSoft() {
        return isDark() ? new Color(0x2A1A1A) : new Color(0xFCE8E8);
    }

    public static Color success() {
        return isDark() ? new Color(0x6FCF97) : new Color(0x047857);
    }

    public static Color successSoft() {
        return isDark() ? new Color(0x163024) : new Color(0xE4F5EC);
    }

    public static Color warning() {
        return isDark() ? new Color(0xE6C07B) : new Color(0xB45309);
    }

    public static Color warningSoft() {
        return isDark() ? new Color(0x2C2414) : new Color(0xF8ECD9);
    }

    public static Color focus() {
        return accent();
    }

    public static Color disabledText() {
        return isDark() ? new Color(0x6B7688) : new Color(0xA39B92);
    }

    public static Color disabledFill() {
        return isDark() ? new Color(0x171D27) : new Color(0xEFEAE3);
    }

    public static void applyUiDefaults() {
        UIManager.put("Panel.background", new ColorUIResource(canvas()));
        UIManager.put("OptionPane.background", new ColorUIResource(surface()));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(text()));
        UIManager.put("Label.foreground", new ColorUIResource(text()));
        UIManager.put("TextField.background", new ColorUIResource(surface()));
        UIManager.put("TextField.foreground", new ColorUIResource(text()));
        UIManager.put("TextField.caretForeground", new ColorUIResource(text()));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(accentSoft()));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(text()));
        UIManager.put("PasswordField.background", new ColorUIResource(surface()));
        UIManager.put("PasswordField.foreground", new ColorUIResource(text()));
        UIManager.put("TextArea.background", new ColorUIResource(surface()));
        UIManager.put("TextArea.foreground", new ColorUIResource(text()));
        UIManager.put("ComboBox.background", new ColorUIResource(surface()));
        UIManager.put("ComboBox.foreground", new ColorUIResource(text()));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(accentSoft()));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(text()));
        UIManager.put("List.background", new ColorUIResource(surface()));
        UIManager.put("List.foreground", new ColorUIResource(text()));
        UIManager.put("List.selectionBackground", new ColorUIResource(accentSoft()));
        UIManager.put("List.selectionForeground", new ColorUIResource(text()));
        UIManager.put("Table.background", new ColorUIResource(surface()));
        UIManager.put("Table.foreground", new ColorUIResource(text()));
        UIManager.put("Table.selectionBackground", new ColorUIResource(accentSoft()));
        UIManager.put("Table.selectionForeground", new ColorUIResource(text()));
        UIManager.put("Table.gridColor", new ColorUIResource(border()));
        UIManager.put("TableHeader.background", new ColorUIResource(surfaceRaised()));
        UIManager.put("TableHeader.foreground", new ColorUIResource(text()));
        UIManager.put("ScrollPane.background", new ColorUIResource(canvas()));
        UIManager.put("Viewport.background", new ColorUIResource(canvas()));
        UIManager.put("ToolTip.background", new ColorUIResource(surfaceRaised()));
        UIManager.put("ToolTip.foreground", new ColorUIResource(text()));
        UIManager.put("CheckBox.foreground", new ColorUIResource(text()));
        UIManager.put("Spinner.background", new ColorUIResource(surface()));
        UIManager.put("Spinner.foreground", new ColorUIResource(text()));
    }

    public static void applyRoot(JComponent component) {
        component.setBackground(canvas());
        component.setForeground(text());
        component.setFont(BODY);
        component.setOpaque(true);
        component.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
    }

    public static void applyTree(Component root) {
        if (root == null) {
            return;
        }
        styleComponent(root);
        if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                applyTree(child);
            }
        }
        root.repaint();
    }

    private static void styleComponent(Component component) {
        if (component instanceof ThemedButton button) {
            button.refreshTheme();
            return;
        }
        if (component instanceof StatusBadge badge) {
            badge.refreshTheme();
            return;
        }
        if (component instanceof CardPanel card) {
            card.refreshTheme();
            return;
        }
        if (component instanceof JLabel label) {
            Object role = label.getClientProperty("themeRole");
            if ("muted".equals(role)) {
                label.setForeground(muted());
            } else if ("accent".equals(role)) {
                label.setForeground(accent());
            } else {
                label.setForeground(text());
            }
            return;
        }
        if (component instanceof JTextField field) {
            styleField(field);
            return;
        }
        if (component instanceof JTextArea area) {
            area.setBackground(surface());
            area.setForeground(text());
            area.setCaretColor(text());
            area.setSelectionColor(accentSoft());
            area.setSelectedTextColor(text());
            return;
        }
        if (component instanceof JComboBox<?> combo) {
            styleCombo(combo);
            return;
        }
        if (component instanceof JCheckBox check) {
            check.setOpaque(false);
            check.setForeground(text());
            return;
        }
        if (component instanceof JScrollPane scroll) {
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.setBackground(canvas());
            scroll.getViewport().setBackground(canvas());
            return;
        }
        if (component instanceof JTable table) {
            styleTable(table);
        }
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY);
        label.setForeground(text());
        label.putClientProperty("themeRole", "body");
        label.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = label(text);
        label.setFont(SMALL);
        label.setForeground(muted());
        label.putClientProperty("themeRole", "muted");
        return label;
    }

    public static JLabel heading(String text) {
        JLabel label = label(text);
        label.setFont(HEADING);
        label.putClientProperty("themeRole", "heading");
        return label;
    }

    public static JLabel title(String text) {
        JLabel label = label(text);
        label.setFont(TITLE);
        label.putClientProperty("themeRole", "title");
        return label;
    }

    public static JLabel display(String text) {
        JLabel label = label(text);
        label.setFont(DISPLAY);
        label.putClientProperty("themeRole", "title");
        return label;
    }

    public static JLabel price(String text) {
        JLabel label = label(text);
        label.setFont(PRICE);
        label.putClientProperty("themeRole", "price");
        markLtr(label);
        return label;
    }

    public static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        styleField(field);
        field.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        return field;
    }

    public static JTextField ltrField(int columns) {
        JTextField field = field(columns);
        field.setComponentOrientation(java.awt.ComponentOrientation.LEFT_TO_RIGHT);
        field.setHorizontalAlignment(JTextField.LEFT);
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleField(field);
        field.setComponentOrientation(java.awt.ComponentOrientation.LEFT_TO_RIGHT);
        return field;
    }

    public static JTextArea area(int rows, int columns) {
        JTextArea area = new JTextArea(rows, columns);
        area.setFont(BODY);
        area.setForeground(text());
        area.setBackground(surface());
        area.setCaretColor(text());
        area.setSelectionColor(accentSoft());
        area.setSelectedTextColor(text());
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        area.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        return area;
    }

    public static JButton primaryButton(String text) {
        return new ThemedButton(text, ButtonStyle.PRIMARY);
    }

    public static JButton secondaryButton(String text) {
        return new ThemedButton(text, ButtonStyle.SECONDARY);
    }

    public static JButton dangerButton(String text) {
        return new ThemedButton(text, ButtonStyle.DANGER);
    }

    public static JButton ghostButton(String text) {
        return new ThemedButton(text, ButtonStyle.GHOST);
    }

    public static JButton quietButton(String text) {
        return new ThemedButton(text, ButtonStyle.QUIET);
    }

    public static JPanel card() {
        return new CardPanel();
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(canvas());
        scroll.setBackground(canvas());
        scroll.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    public static StatusBadge statusBadge(String text, Color tone, Color soft) {
        return new StatusBadge(text, tone, soft);
    }

    public static void markLtr(JComponent component) {
        component.setComponentOrientation(java.awt.ComponentOrientation.LEFT_TO_RIGHT);
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(BODY);
        combo.setBackground(surface());
        combo.setForeground(text());
        combo.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        combo.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(border(), RADIUS_SM),
                new EmptyBorder(6, 10, 6, 10)));
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(36);
        table.setFillsViewportHeight(true);
        table.setBackground(surface());
        table.setForeground(text());
        table.setSelectionBackground(accentSoft());
        table.setSelectionForeground(text());
        table.setGridColor(border());
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        JTableHeader header = table.getTableHeader();
        header.setFont(BUTTON);
        header.setBackground(surfaceRaised());
        header.setForeground(muted());
        header.setReorderingAllowed(false);
    }

    public static void styleField(JTextField field) {
        field.setFont(BODY);
        field.setForeground(text());
        field.setBackground(surface());
        field.setCaretColor(text());
        field.setSelectionColor(accentSoft());
        field.setSelectedTextColor(text());
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(border(), RADIUS_SM),
                new EmptyBorder(9, 12, 9, 12)));
    }

    public static void paintIcon(Graphics2D g2, IconKind kind, int x, int y, int size, Color color) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int s = size;
        switch (kind) {
            case CATALOG -> {
                g2.drawRoundRect(x, y, s, s, 3, 3);
                g2.drawLine(x + s / 3, y, x + s / 3, y + s);
                g2.drawLine(x, y + s / 3, x + s, y + s / 3);
            }
            case CART -> {
                g2.drawRoundRect(x + 1, y + 4, s - 2, s - 6, 3, 3);
                g2.drawLine(x + 3, y + 4, x + 5, y + 1);
                g2.drawLine(x + s - 3, y + 4, x + s - 5, y + 1);
            }
            case ORDERS -> {
                g2.drawRoundRect(x + 2, y, s - 4, s, 3, 3);
                g2.drawLine(x + 5, y + 4, x + s - 5, y + 4);
                g2.drawLine(x + 5, y + s / 2, x + s - 5, y + s / 2);
                g2.drawLine(x + 5, y + s - 4, x + s - 5, y + s - 4);
            }
            case ADDRESS -> {
                g2.drawOval(x + 2, y + 1, s - 4, s - 4);
                g2.drawLine(x + s / 2, y + s / 2 - 1, x + s / 2, y + s);
            }
            case PROFILE -> {
                g2.drawOval(x + 4, y + 1, s - 8, s - 8);
                g2.drawArc(x + 1, y + s / 2, s - 2, s - 2, 20, 140);
            }
            case ADMIN -> {
                g2.drawOval(x + 2, y + 2, s - 4, s - 4);
                g2.drawLine(x + s / 2, y, x + s / 2, y + 3);
                g2.drawLine(x + s / 2, y + s - 3, x + s / 2, y + s);
                g2.drawLine(x, y + s / 2, x + 3, y + s / 2);
                g2.drawLine(x + s - 3, y + s / 2, x + s, y + s / 2);
            }
            case ORDERS_ALL -> {
                g2.drawRect(x + 1, y + 2, s - 2, s - 4);
                g2.drawLine(x + 4, y + 5, x + s - 4, y + 5);
                g2.drawLine(x + 4, y + s / 2 + 1, x + s - 4, y + s / 2 + 1);
            }
            default -> {
            }
        }
    }

    public static final class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component component, Graphics graphics, int x, int y,
                int width, int height) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(component instanceof JComponent jc && jc.hasFocus() ? focus() : color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component component) {
            return new Insets(1, 1, 1, 1);
        }
    }

    public static final class CardPanel extends JPanel {
        public CardPanel() {
            setOpaque(false);
            setBorder(new EmptyBorder(SPACE_MD, SPACE_MD, SPACE_MD, SPACE_MD));
            setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        }

        public void refreshTheme() {
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(surface());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
            g2.setColor(border());
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    public static final class ThemedButton extends JButton {
        private final ButtonStyle style;

        public ThemedButton(String text, ButtonStyle style) {
            super(text);
            this.style = style;
            setFont(BUTTON);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(9, 16, 9, 16));
            setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
            refreshTheme();
        }

        public void refreshTheme() {
            setForeground(fg());
            repaint();
        }

        private Color fg() {
            if (!isEnabled()) {
                return disabledText();
            }
            return switch (style) {
                case PRIMARY -> onAccent();
                case DANGER -> danger();
                case SECONDARY, GHOST, QUIET -> text();
            };
        }

        private Color fill() {
            boolean hover = getModel().isRollover();
            boolean pressed = getModel().isPressed();
            if (!isEnabled()) {
                return disabledFill();
            }
            return switch (style) {
                case PRIMARY -> pressed ? accent().darker() : hover ? soft(accent()) : accent();
                case SECONDARY -> pressed ? accentSoft() : hover ? surfaceRaised() : surface();
                case DANGER -> pressed ? dangerSoft().darker() : hover ? soft(dangerSoft()) : dangerSoft();
                case GHOST, QUIET -> pressed || hover ? accentSoft() : new Color(0, 0, 0, 0);
            };
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS_SM, RADIUS_SM);
            if (style == ButtonStyle.SECONDARY || style == ButtonStyle.GHOST) {
                g2.setColor(hasFocus() ? focus() : border());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS_SM, RADIUS_SM);
            } else if (hasFocus()) {
                g2.setColor(focus());
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, RADIUS_SM - 2, RADIUS_SM - 2);
            }
            g2.dispose();
            setForeground(fg());
            super.paintComponent(graphics);
        }
    }

    public static final class StatusBadge extends JLabel {
        private Color tone;
        private Color soft;

        public StatusBadge(String text, Color tone, Color soft) {
            super("  " + text + "  ");
            this.tone = tone;
            this.soft = soft;
            setFont(SMALL);
            setOpaque(false);
            setBorder(new EmptyBorder(3, 8, 3, 8));
            refreshTheme();
        }

        public void setTone(Color tone, Color soft) {
            this.tone = tone;
            this.soft = soft;
            refreshTheme();
        }

        public void refreshTheme() {
            setForeground(tone);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(soft);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 999, 999);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private static Color soft(Color color) {
        return new Color(
                Math.min(255, color.getRed() + 16),
                Math.min(255, color.getGreen() + 16),
                Math.min(255, color.getBlue() + 16));
    }
}
