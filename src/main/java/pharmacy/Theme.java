package pharmacy;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Enumeration;

/** Shared colours, fonts and small UI helpers so all screens look consistent. */
public final class Theme {

    public static final Color PRIMARY = new Color(0x1B7F4B);
    public static final Color PRIMARY_DARK = new Color(0x145A36);
    public static final Color PRIMARY_LIGHT = new Color(0xE3F1E9);
    public static final Color BG = new Color(0xF3F8F5);
    public static final Color BORDER = new Color(0xC5D6CB);
    public static final Color TEXT = new Color(0x1F2D26);
    public static final Color MUTED = new Color(0x6B7C73);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color ACCENT = new Color(0x2A7DB8);

    public static final Font BASE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font SMALL_BOLD = new Font("SansSerif", Font.BOLD, 12);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font BIG = new Font("SansSerif", Font.BOLD, 26);

    private Theme() { }

    public static void init() {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object k = keys.nextElement();
            if (k.toString().endsWith(".font")) UIManager.put(k, BASE);
        }
        UIManager.put("OptionPane.messageFont", BASE);
        UIManager.put("OptionPane.buttonFont", BOLD);
    }

    // ---------------------------------------------------------------- components
    public static class HintField extends JTextField {
        private final String hint;
        public HintField(String hint) { this.hint = hint; style(this); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x9AA9A0));
                g2.setFont(getFont());
                Insets in = getInsets();
                g2.drawString(hint, in.left, (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
                g2.dispose();
            }
        }
    }

    public static class RoundButton extends JButton {
        private final Color base;
        private final boolean outline;
        public RoundButton(String text, Color base, boolean outline) {
            super(text);
            this.base = base; this.outline = outline;
            setFont(BOLD);
            setForeground(outline ? base : Color.WHITE);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 20, 8, 20));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1, h = getHeight() - 1;
            if (outline) {
                g2.setColor(getModel().isRollover() ? PRIMARY_LIGHT : Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
                g2.setColor(base);
                g2.drawRoundRect(0, 0, w, h, 10, 10);
            } else {
                Color c = base;
                if (getModel().isPressed()) c = base.darker();
                else if (getModel().isRollover()) c = base.brighter();
                g2.setColor(c);
                g2.fillRoundRect(0, 0, w + 1, h + 1, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton primaryButton(String text) { return new RoundButton(text, PRIMARY, false); }
    public static JButton outlineButton(String text) { return new RoundButton(text, PRIMARY, true); }

    public static void style(JTextComponent c) {
        c.setFont(BASE);
        c.setForeground(TEXT);
        c.setBackground(Color.WHITE);
        c.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(5, 9, 5, 9)));
        if (!(c instanceof JTextArea)) c.setPreferredSize(new Dimension(c.getPreferredSize().width, 34));
    }

    public static JTextField field() { JTextField f = new JTextField(); style(f); return f; }
    public static JPasswordField passwordField() { JPasswordField f = new JPasswordField(); style(f); return f; }

    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setFont(BASE);
        c.setBackground(Color.WHITE);
        c.setPreferredSize(new Dimension(c.getPreferredSize().width, 34));
        return c;
    }

    public static JLabel link(String text, Runnable action) {
        JLabel l = new JLabel(text);
        l.setFont(BASE);
        l.setForeground(ACCENT);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
        });
        return l;
    }

    public static JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(SMALL_BOLD);
        l.setForeground(TEXT);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    public static JPanel row(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 14, 0));
        p.setOpaque(false);
        p.add(a); p.add(b);
        return p;
    }

    public static JPanel vbox() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    public static void addRow(JPanel box, JComponent c, int gapAbove) {
        if (gapAbove > 0) box.add(Box.createVerticalStrut(gapAbove));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        box.add(c);
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(TITLE);
        l.setForeground(PRIMARY_DARK);
        return l;
    }

    // ---------------------------------------------------------------- header / shells
    private static class LogoIcon implements Icon {
        public int getIconWidth() { return 26; }
        public int getIconHeight() { return 26; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, 26, 26, 8, 8);
            g2.setColor(PRIMARY);
            g2.fillRoundRect(x + 10, y + 5, 6, 16, 2, 2);
            g2.fillRoundRect(x + 5, y + 10, 16, 6, 2, 2);
            g2.dispose();
        }
    }

    public static JPanel header(String screenName) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(PRIMARY);
        h.setBorder(new EmptyBorder(11, 18, 11, 18));
        JLabel left = new JLabel("PHARMACY MANAGEMENT SYSTEM", new LogoIcon(), SwingConstants.LEFT);
        left.setIconTextGap(10);
        left.setFont(new Font("SansSerif", Font.BOLD, 15));
        left.setForeground(Color.WHITE);
        JLabel right = new JLabel(screenName);
        right.setFont(SMALL_BOLD);
        right.setForeground(new Color(0xD5EBDD));
        h.add(left, BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    /** Centered white card on a light background (login / create account / forgot password). */
    public static JPanel authShell(String screenName, String title, JComponent form, int cardWidth) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(header(screenName), BorderLayout.NORTH);
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BG);
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(26, 32, 28, 32)));
        JLabel t = title(title);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(t);
        card.add(Box.createVerticalStrut(18));
        form.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(form);
        card.setPreferredSize(new Dimension(cardWidth, card.getPreferredSize().height));
        center.add(card);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    /** Header + sidebar + content area (dashboard / directory / add patient). */
    public static JPanel appShell(Component frame, String screenName, String active, JComponent content) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(header(screenName), BorderLayout.NORTH);
        root.add(new SidebarPanel(frame, active), BorderLayout.WEST);
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));
        body.add(content, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        return root;
    }

    // ---------------------------------------------------------------- tables
    public static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JScrollPane table(JTable t) {
        t.setRowHeight(28);
        t.setFont(BASE);
        t.setShowGrid(true);
        t.setGridColor(new Color(0xE0E9E3));
        t.setSelectionBackground(PRIMARY_LIGHT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setIntercellSpacing(new Dimension(1, 1));
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF7FAF8));
                setForeground(TEXT);
                if (v instanceof String str && !sel) {
                    if (str.startsWith("View /")) setForeground(ACCENT);
                    else if (str.equals("Expired") || str.equals("Out of stock")) setForeground(DANGER);
                    else if (str.equals("Low stock") || str.equals("Expires soon")) setForeground(new Color(0xB9770E));
                    else if (str.equals("OK")) setForeground(PRIMARY);
                }
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, cell);
        DefaultTableCellRenderer head = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                setBackground(PRIMARY_DARK);
                setForeground(Color.WHITE);
                setFont(SMALL_BOLD);
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
        t.getTableHeader().setDefaultRenderer(head);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(100, 30));
        JScrollPane sp = new JScrollPane(t);
        sp.setColumnHeaderView(t.getTableHeader());
        sp.setBorder(new LineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static JButton dangerButton(String text) { return new RoundButton(text, DANGER, false); }

    /** Limits the length of a text field and optionally accepts digits only (typing/pasting other characters is ignored). */
    public static void limit(JTextComponent c, int max, boolean digitsOnly) {
        ((AbstractDocument) c.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
                replace(fb, off, 0, s, a);
            }
            @Override public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
                if (s == null) s = "";
                if (digitsOnly) s = s.replaceAll("\\D", "");
                int allowed = max - (fb.getDocument().getLength() - len);
                if (s.length() > allowed) s = s.substring(0, Math.max(allowed, 0));
                super.replace(fb, off, len, s, a);
            }
        });
    }

    // ---------------------------------------------------------------- dialogs
    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Please check", JOptionPane.WARNING_MESSAGE);
    }
    public static void info(Component parent, String title, String msg) {
        JOptionPane.showMessageDialog(parent, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
