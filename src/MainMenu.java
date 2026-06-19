package tokoberkahjaya;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;

public class MainMenu extends JFrame {

    private final int    userId;
    private final String userName;
    private final String userLevel;

    private JPanel contentArea;
    private final java.util.List<SidebarItem> menuItems = new ArrayList<>();
    private int activeIndex = 0;

    // ── Sidebar menu definition ─────────────────────────────────────────────
    static final Object[][] MENUS = {
        // { icon, label, panelClass }
        {"🏠", "Dashboard",  "dashboard"},
        {"👤", "Customer",   "customer"},
        {"📦", "Barang",     "barang"},
        {"🧾", "Transaksi",  "transaksi"},
        {"📊", "Laporan",    "laporan"},
    };

    public MainMenu(int userId, String userName, String userLevel) {
        this.userId    = userId;
        this.userName  = userName;
        this.userLevel = userLevel;
        Theme.applyGlobalUI();
        initUI();
    }

    private void initUI() {
        setTitle("Toko Berkah Jaya – " + capitalize(userLevel) + " | " + userName);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_MAIN);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(Theme.BG_MAIN);
        root.add(contentArea, BorderLayout.CENTER);

        showPanel(0); // Dashboard by default
    }

    // ── Sidebar ─────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.BG_SIDEBAR,
                    0, getHeight(), new Color(0x3A1E1C));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(Theme.SIDEBAR_W, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);

        // ── Logo area ──
        JPanel logoArea = new JPanel();
        logoArea.setOpaque(false);
        logoArea.setLayout(new BoxLayout(logoArea, BoxLayout.Y_AXIS));
        logoArea.setBorder(BorderFactory.createEmptyBorder(28, 0, 24, 0));

        JLabel iconLogo = new JLabel("🛒");
        iconLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLogo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel appName = new JLabel("Berkah Jaya");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(CENTER_ALIGNMENT);

        JLabel versionLbl = new JLabel("v1.0  •  " + capitalize(userLevel));
        versionLbl.setFont(Theme.FONT_SMALL);
        versionLbl.setForeground(new Color(0xAA8880));
        versionLbl.setAlignmentX(CENTER_ALIGNMENT);

        // role badge
        JLabel roleBadge = new JLabel(" " + userLevel.toUpperCase() + " ");
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleBadge.setForeground(Color.WHITE);
        roleBadge.setOpaque(true);
        roleBadge.setBackground("admin".equals(userLevel) ? Theme.ACCENT : Theme.INFO);
        roleBadge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        roleBadge.setAlignmentX(CENTER_ALIGNMENT);

        logoArea.add(iconLogo);
        logoArea.add(Box.createVerticalStrut(6));
        logoArea.add(appName);
        logoArea.add(Box.createVerticalStrut(4));
        logoArea.add(roleBadge);
        sidebar.add(logoArea);

        // ── Divider ──
        sidebar.add(makeDivider());

        // ── Menu items ──
        for (int i = 0; i < MENUS.length; i++) {
            final int idx = i;
            String icon  = (String) MENUS[i][0];
            String label = (String) MENUS[i][1];
            SidebarItem item = new SidebarItem(icon, label, idx == activeIndex);
            item.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { showPanel(idx); }
            });
            menuItems.add(item);
            sidebar.add(item);
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(makeDivider());

        // ── User info ──
        JPanel userInfo = new JPanel();
        userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));

        JLabel lbName = new JLabel(userName);
        lbName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbName.setForeground(Theme.TEXT_SIDEBAR);
        lbName.setAlignmentX(CENTER_ALIGNMENT);
        userInfo.add(lbName);

        sidebar.add(userInfo);

        // ── Logout ──
        SidebarItem logoutItem = new SidebarItem("🚪", "Keluar", false);
        logoutItem.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { doLogout(); }
        });
        sidebar.add(logoutItem);
        sidebar.add(Box.createVerticalStrut(16));

        return sidebar;
    }

    private JPanel makeDivider() {
        JPanel d = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0xFF,0xFF,0xFF,25));
                g.drawLine(16, 0, getWidth()-16, 0);
            }
        };
        d.setOpaque(false);
        d.setPreferredSize(new Dimension(Theme.SIDEBAR_W, 1));
        d.setMaximumSize(new Dimension(Theme.SIDEBAR_W, 1));
        return d;
    }

    // ── Panel switching ─────────────────────────────────────────────────────
    void showPanel(int idx) {
        activeIndex = idx;
        for (int i = 0; i < menuItems.size(); i++) {
            menuItems.get(i).setActive(i == idx);
        }

        contentArea.removeAll();
        JPanel panel;
        String key = (String) MENUS[idx][2];
        switch (key) {
            case "dashboard":  panel = new DashboardPanel(userId, userLevel);                           break;
            case "customer":   panel = new FormCustomer(userId, userLevel);                             break;
            case "barang":     panel = new FormBarang(userId, userLevel);                               break;
            case "transaksi":  panel = new FormTransaksi(userId, userLevel, () -> showPanel(4));        break;
            case "laporan":    panel = new FormLaporan(userId, userLevel);                              break;
            default:           panel = new JPanel();
        }
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ── Logout ──────────────────────────────────────────────────────────────
    private void doLogout() {
        int r = JOptionPane.showConfirmDialog(this,
            "Yakin ingin keluar dari aplikasi?", "Konfirmasi Keluar",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
        }
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }

    // ── Inner: Sidebar menu item ─────────────────────────────────────────────
    class SidebarItem extends JPanel {
        private boolean active;
        private final String icon, label;

        SidebarItem(String icon, String label, boolean active) {
            this.icon = icon; this.label = label; this.active = active;
            setOpaque(false);
            setPreferredSize(new Dimension(Theme.SIDEBAR_W, 46));
            setMaximumSize(new Dimension(Theme.SIDEBAR_W, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                boolean hover = false;
                @Override public void mouseEntered(MouseEvent e) { hover=true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover=false; repaint(); }
            });
        }

        public void setActive(boolean a) { active=a; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                // active pill background
                g2.setColor(new Color(0xFF,0xFF,0xFF, 22));
                g2.fill(new RoundRectangle2D.Float(8, 4, getWidth()-16, getHeight()-8, 10, 10));
                // left accent bar
                g2.setColor(Theme.ACCENT_LIGHT);
                g2.fill(new RoundRectangle2D.Float(8, 10, 3, getHeight()-20, 3, 3));
            } else {
                // hover
                // handled by repaint trigger; check with a flag
            }

            // icon
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 17));
            g2.setColor(active ? Color.WHITE : new Color(0xCC9A8E));
            g2.drawString(icon, 22, getHeight()/2 + 6);

            // label
            g2.setFont(active
                ? new Font("Segoe UI", Font.BOLD, 13)
                : new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(active ? Color.WHITE : new Color(0xBB9A92));
            g2.drawString(label, 52, getHeight()/2 + 5);

            g2.dispose();
        }
    }
}
