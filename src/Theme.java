package tokoberkahjaya;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class Theme {

    // ── Palette ────────────────────────────────────────────────────────────
    public static final Color BG_MAIN       = new Color(0xFDF6EE);
    public static final Color BG_SIDEBAR    = new Color(0x4A2C2A);
    public static final Color BG_SIDEBAR_LT = new Color(0x6B3F3B);
    public static final Color BG_CARD       = new Color(0xFFFFFF);
    public static final Color BG_INPUT      = new Color(0xFFF8F2);
    public static final Color BG_HOVER      = new Color(0x5C3430);
    public static final Color BG_TABLE_ALT  = new Color(0xFFF3E8);

    public static final Color ACCENT        = new Color(0xC0694A);
    public static final Color ACCENT_DARK   = new Color(0x9C4A35);
    public static final Color ACCENT_LIGHT  = new Color(0xE8896A);

    public static final Color TEXT_PRIMARY   = new Color(0x2D1B17);
    public static final Color TEXT_SECONDARY = new Color(0x7A5C56);
    public static final Color TEXT_MUTED     = new Color(0xB09088);
    public static final Color TEXT_WHITE     = Color.WHITE;
    public static final Color TEXT_SIDEBAR   = new Color(0xF5E6DC);

    public static final Color BORDER_LIGHT  = new Color(0xE8D5C8);
    public static final Color BORDER_FOCUS  = new Color(0xC0694A);

    public static final Color SUCCESS       = new Color(0x5A9E6F);
    public static final Color WARNING       = new Color(0xE8A83A);
    public static final Color DANGER        = new Color(0xD95B5B);
    public static final Color INFO          = new Color(0x5B8DD9);

    // ── Typography ─────────────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,   22);
    public static final Font FONT_HEADER  = new Font("Segoe UI", Font.BOLD,   16);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD,   13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN,  13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN,  11);
    public static final Font FONT_ICON    = new Font("Segoe UI Emoji", Font.PLAIN, 18);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.PLAIN,  12);

    // ── Dimensions ─────────────────────────────────────────────────────────
    public static final int SIDEBAR_W  = 220;
    public static final int CORNER_R   = 14;

    // ── Shadows & borders ──────────────────────────────────────────────────
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            new ShadowBorder(),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        );
    }

    public static Border roundedBorder(Color color) {
        return new RoundedLineBorder(color, 1, CORNER_R);
    }

    public static Border inputBorder() {
        return BorderFactory.createCompoundBorder(
            new RoundedLineBorder(BORDER_LIGHT, 1, 8),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );
    }

    public static Border focusBorder() {
        return BorderFactory.createCompoundBorder(
            new RoundedLineBorder(BORDER_FOCUS, 2, 8),
            BorderFactory.createEmptyBorder(4, 9, 4, 9)
        );
    }

    // ── Component Factories ────────────────────────────────────────────────

    /** Primary action button */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(ACCENT_DARK);
                } else if (getModel().isRollover()) {
                    g2.setColor(ACCENT_LIGHT);
                } else {
                    g2.setColor(ACCENT);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(TEXT_WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        styleButton(btn, ACCENT, TEXT_WHITE);
        return btn;
    }

    /** Secondary / outline button */
    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover() ? new Color(0xFFF0E8) : BG_CARD;
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(ACCENT);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.setColor(ACCENT);
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        styleButton(btn, BG_CARD, ACCENT);
        return btn;
    }

    /** Danger / delete button */
    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isPressed() ? new Color(0xB03030)
                         : getModel().isRollover() ? new Color(0xE06060)
                         : DANGER;
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(TEXT_WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        styleButton(btn, DANGER, TEXT_WHITE);
        return btn;
    }

    private static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_SUBHEAD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 36));
    }

    public static JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY);
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setBorder(inputBorder());
        f.setCaretColor(ACCENT);
        return f;
    }

    public static JTextField styledField(String placeholder) {
        JTextField f = styledField();
        f.setText(placeholder);
        f.setForeground(TEXT_MUTED);
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (f.getText().equals(placeholder)) { f.setText(""); f.setForeground(TEXT_PRIMARY); }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(placeholder); f.setForeground(TEXT_MUTED); }
            }
        });
        return f;
    }

    public static JPasswordField styledPassword() {
        JPasswordField f = new JPasswordField();
        f.setFont(FONT_BODY);
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setBorder(inputBorder());
        f.setCaretColor(ACCENT);
        return f;
    }

    public static JComboBox<String> styledCombo() {
        JComboBox<String> c = new JComboBox<>();
        c.setFont(FONT_BODY);
        c.setBackground(BG_INPUT);
        c.setForeground(TEXT_PRIMARY);
        c.setBorder(inputBorder());
        c.setFocusable(false);
        return c;
    }

    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_HEADER);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    public static JLabel bodyLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_SECONDARY);
        return l;
    }

    /** Rounded card panel */
    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0,18));
                g2.fill(new RoundRectangle2D.Float(3, 4, getWidth()-3, getHeight()-3, CORNER_R, CORNER_R));
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-3, getHeight()-4, CORNER_R, CORNER_R));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return p;
    }

    /** Styled JTable */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(BG_CARD);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(0xF3D9CC));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(FONT_SUBHEAD);
        table.getTableHeader().setBackground(new Color(0xF0E0D4));
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        table.getTableHeader().setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : BG_TABLE_ALT);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    public static JScrollPane styledScroll(JComponent comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        return sp;
    }

    // ── Inner: Thin scrollbar ───────────────────────────────────────────────
    static class ThinScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(0xC0A090);
        }
        @Override protected JButton createDecreaseButton(int o) { return zeroBtn(); }
        @Override protected JButton createIncreaseButton(int o) { return zeroBtn(); }
        private JButton zeroBtn() {
            JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fill(new RoundRectangle2D.Float(r.x+2, r.y+2, r.width-4, r.height-4, 6, 6));
            g2.dispose();
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(0xEEE0D5));
            g2.fillRect(r.x, r.y, r.width, r.height);
            g2.dispose();
        }
    }

    // ── Inner: Rounded border ───────────────────────────────────────────────
    public static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int thick, arc;
        public RoundedLineBorder(Color c, int t, int a) { color=c; thick=t; arc=a; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thick));
            g2.draw(new RoundRectangle2D.Float(x+0.5f, y+0.5f, w-1, h-1, arc, arc));
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(thick,thick,thick,thick); }
    }

    // ── Inner: Shadow border ────────────────────────────────────────────────
    public static class ShadowBorder extends AbstractBorder {
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {}
        @Override public Insets getBorderInsets(Component c) { return new Insets(2,2,6,6); }
    }

    // ── UIManager global setup ─────────────────────────────────────────────
    public static void applyGlobalUI() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}

        // ── General ──
        UIManager.put("Panel.background",            BG_MAIN);
        UIManager.put("TextField.background",        BG_INPUT);
        UIManager.put("TextField.foreground",        TEXT_PRIMARY);
        UIManager.put("ComboBox.background",         BG_INPUT);
        UIManager.put("ComboBox.foreground",         TEXT_PRIMARY);
        UIManager.put("ScrollPane.background",       BG_MAIN);
        UIManager.put("Table.background",            BG_CARD);
        UIManager.put("TableHeader.background",      new Color(0xF0E0D4));

        // ── OptionPane (JOptionPane & JDialog popup) ──
        // Warna background dialog & panel di dalamnya
        UIManager.put("OptionPane.background",       BG_MAIN);
        UIManager.put("OptionPane.messageAreaBorder",BorderFactory.createEmptyBorder(12, 12, 8, 12));
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont",      FONT_BODY);

        // Tombol di OptionPane — pakai warna gelap agar teks putih terlihat jelas
        UIManager.put("OptionPane.buttonFont",       FONT_SUBHEAD);
        UIManager.put("OptionPane.buttonAreaBorder", BorderFactory.createEmptyBorder(0, 8, 10, 8));

        // FIX UTAMA: Button bawaan Swing di Windows LAF
        // setForeground TEXT_PRIMARY (gelap) supaya teks selalu terbaca
        // apapun background-nya
        UIManager.put("Button.background",           ACCENT);
        UIManager.put("Button.foreground",           TEXT_WHITE);
        UIManager.put("Button.select",               ACCENT_DARK);
        UIManager.put("Button.focus",                new Color(0, 0, 0, 0)); // hapus focus ring
        UIManager.put("Button.font",                 FONT_SUBHEAD);

        // Windows LAF kadang override foreground → paksa dengan key ini juga
        UIManager.put("Button.shadow",               ACCENT_DARK);
        UIManager.put("Button.darkShadow",           ACCENT_DARK);
        UIManager.put("Button.light",                ACCENT_LIGHT);
        UIManager.put("Button.highlight",            ACCENT_LIGHT);
    }
}