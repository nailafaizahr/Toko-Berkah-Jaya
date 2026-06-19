package tokoberkahjaya;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

public class FormLogin extends JFrame {

    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JButton        btnLogin;
    private JLabel         lblError;

    // Login result
    private int    loggedUserId;
    private String loggedLevel;
    private String loggedName;

    public FormLogin() {
        Theme.applyGlobalUI();
        initUI();
    }

    private void initUI() {
        setTitle("Toko Berkah Jaya – Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 900, 560, 24, 24));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_MAIN);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24));
                g2.dispose();
            }
        };
        root.setOpaque(false);
        setContentPane(root);

        // ── Left decorative panel ──────────────────────────────────────────
        JPanel left = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // gradient from dark espresso to medium brown
                GradientPaint gp = new GradientPaint(
                    0, 0, Theme.BG_SIDEBAR,
                    0, getHeight(), new Color(0x7A4A40));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()+20, getHeight(), 24, 24));

                // decorative circles
                g2.setColor(new Color(0xFF,0xFF,0xFF, 15));
                g2.fillOval(-80, -80, 320, 320);
                g2.fillOval(getWidth()-120, getHeight()-150, 260, 260);

                g2.setColor(new Color(0xFF,0xFF,0xFF, 8));
                g2.fillOval(30, getHeight()-200, 180, 180);

                g2.dispose();
            }
        };
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(380, 560));
        left.setLayout(new GridBagLayout());

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));

        JLabel ico = new JLabel("");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        ico.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Berkah Jaya");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Point of Sale System");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(new Color(0xF5E6DC));
        sub.setAlignmentX(CENTER_ALIGNMENT);

        JPanel divider = new JPanel();
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(60, 3));
        divider.setMaximumSize(new Dimension(60, 3));
        divider.setAlignmentX(CENTER_ALIGNMENT);
        divider.setBackground(Theme.ACCENT_LIGHT);

        JLabel tagline = new JLabel("<html><div style='text-align:center;'>Kelola toko Anda<br>dengan mudah & efisien</div></html>");
        tagline.setFont(Theme.FONT_SMALL);
        tagline.setForeground(new Color(0xD4B8B0));
        tagline.setHorizontalAlignment(SwingConstants.CENTER);
        tagline.setAlignmentX(CENTER_ALIGNMENT);

        brandBox.add(ico);
        brandBox.add(Box.createVerticalStrut(12));
        brandBox.add(title);
        brandBox.add(Box.createVerticalStrut(6));
        brandBox.add(sub);
        brandBox.add(Box.createVerticalStrut(16));
        brandBox.add(tagline);

        left.add(brandBox);

        // ── Right login form ───────────────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        JPanel formCard = Theme.card();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        // Title
        JLabel loginTitle = new JLabel("Selamat Datang");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        loginTitle.setForeground(Theme.TEXT_PRIMARY);
        loginTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel loginSub = new JLabel("Silakan masuk ke akun Anda");
        loginSub.setFont(Theme.FONT_BODY);
        loginSub.setForeground(Theme.TEXT_MUTED);
        loginSub.setAlignmentX(LEFT_ALIGNMENT);

        // Username
        JLabel lbUser = new JLabel("Username");
        lbUser.setFont(Theme.FONT_LABEL);
        lbUser.setForeground(Theme.TEXT_SECONDARY);
        lbUser.setAlignmentX(LEFT_ALIGNMENT);

        txtUsername = Theme.styledField();
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtUsername.setAlignmentX(LEFT_ALIGNMENT);

        // Password
        JLabel lbPass = new JLabel("Password");
        lbPass.setFont(Theme.FONT_LABEL);
        lbPass.setForeground(Theme.TEXT_SECONDARY);
        lbPass.setAlignmentX(LEFT_ALIGNMENT);

        txtPassword = Theme.styledPassword();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);

        // Error label
        lblError = new JLabel(" ");
        lblError.setFont(Theme.FONT_SMALL);
        lblError.setForeground(Theme.DANGER);
        lblError.setAlignmentX(LEFT_ALIGNMENT);

        // Login button
        btnLogin = Theme.primaryButton("Masuk");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> doLogin());

        // Enter key
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        });

        // Close button (top-right)
        JButton btnClose = new JButton("Close");
        btnClose.setFont(Theme.FONT_BODY);
        btnClose.setForeground(Theme.TEXT_MUTED);
        btnClose.setBackground(new Color(0,0,0,0));
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> System.exit(0));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setAlignmentX(LEFT_ALIGNMENT);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        topRow.add(new JLabel(), BorderLayout.CENTER);
        topRow.add(btnClose, BorderLayout.EAST);

        formCard.add(topRow);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(loginTitle);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(loginSub);
        formCard.add(Box.createVerticalStrut(24));
        formCard.add(lbUser);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(txtUsername);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(lbPass);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(txtPassword);
        formCard.add(Box.createVerticalStrut(6));
        formCard.add(lblError);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(btnLogin);

        right.add(formCard);

        root.add(left,  BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);

        // drag to move (since undecorated)
        MouseAdapter drag = new MouseAdapter() {
            int startX, startY;
            public void mousePressed(MouseEvent e) { startX=e.getX(); startY=e.getY(); }
            public void mouseDragged(MouseEvent e) {
                setLocation(getX()+e.getX()-startX, getY()+e.getY()-startY);
            }
        };
        left.addMouseListener(drag);
        left.addMouseMotionListener(drag);
    }

    private void doLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("⚠ Username dan password wajib diisi.");
            return;
        }

        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(
                "SELECT id_user, nama_lengkap, level FROM tb_user " +
                "WHERE username=? AND password=?");
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                loggedUserId = rs.getInt("id_user");
                loggedLevel  = rs.getString("level");
                loggedName   = rs.getString("nama_lengkap");
                rs.close(); ps.close();

                dispose();
                SwingUtilities.invokeLater(() -> {
                    MainMenu mm = new MainMenu(loggedUserId, loggedName, loggedLevel);
                    mm.setVisible(true);
                });
            } else {
                rs.close(); ps.close();
                lblError.setText("✗ Username atau password salah.");
                txtPassword.setText("");
            }
        } catch (SQLException ex) {
            lblError.setText("✗ Error DB: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}
