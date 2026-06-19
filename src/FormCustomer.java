package tokoberkahjaya;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;

public class FormCustomer extends JPanel {

    private final int    userId;
    private final String userLevel;

    private JTextField        txtId, txtNama, txtAlamat, txtTelepon, txtSearch;
    private JButton           btnSave, btnUpdate, btnDelete, btnClear;
    private JTable            table;
    private DefaultTableModel tableModel;

    // ── Warna tema Warm Latte ───────────────────────────────────────────────
    private static final Color C_BG     = new Color(0xF5EDE4);
    private static final Color C_WHITE  = Color.WHITE;
    private static final Color C_ACCENT = new Color(0x8B5E3C);
    private static final Color C_DARK   = new Color(0x3D2108);
    private static final Color C_BORDER = new Color(0xECDDD4);
    private static final Color C_LABEL  = new Color(0x9C7A60);
    private static final Color C_SOFT   = new Color(0xFDF7F3);
    private static final Color C_ERR_BG = new Color(0xFCEBEB);
    private static final Color C_ERR_BD = new Color(0xF09595);

    public FormCustomer(int userId, String userLevel) {
        this.userId    = userId;
        this.userLevel = userLevel;
        setBackground(C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        buildUI();
        loadTable("");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BUILD UI
    // ════════════════════════════════════════════════════════════════════════
    private void buildUI() {
        JLabel title = new JLabel("Manajemen Customer");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(C_DARK);
        title.setBorder(new EmptyBorder(0, 0, 14, 0));
        add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildFormPanel(), buildTablePanel());
        split.setBorder(null);
        split.setDividerSize(8);
        split.setDividerLocation(340);
        split.setResizeWeight(0.0);
        split.setBackground(C_BG);
        add(split, BorderLayout.CENTER);
    }

    // ── Form kiri ──────────────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 0, 0, 8));

        JPanel card = makeCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        addLbl(card, "ID Customer *");
        txtId = styledField(false);
        txtId.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtId.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtId);
        card.add(Box.createVerticalStrut(10));

        addLbl(card, "Nama Customer *");
        txtNama = styledField(false);
        txtNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtNama.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtNama);
        card.add(Box.createVerticalStrut(10));

        addLbl(card, "Alamat");
        txtAlamat = styledField(false);
        txtAlamat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtAlamat.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtAlamat);
        card.add(Box.createVerticalStrut(10));

        // ── No. Telepon: hanya angka ────────────────────────────────────
        addLbl(card, "No. Telepon  \u0028hanya angka\u0029");
        txtTelepon = numericField(15);
        txtTelepon.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtTelepon.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtTelepon);
        card.add(Box.createVerticalStrut(20));

        // ── Tombol CRUD ──────────────────────────────────────────────────
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnGrid.setAlignmentX(LEFT_ALIGNMENT);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        btnSave   = accentButton("Simpan");
        btnUpdate = outlineButton("Update");
        btnDelete = dangerButton("Hapus");
        btnClear  = outlineButton("Bersihkan");

        btnSave.addActionListener(e   -> doSave());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnClear.addActionListener(e  -> clearForm());

        // ── Hak akses: hanya admin yang bisa hapus ───────────────────────
        boolean isAdmin = "admin".equalsIgnoreCase(userLevel);
        btnDelete.setEnabled(isAdmin);
        if (!isAdmin) {
            btnDelete.setToolTipText("Hanya admin yang dapat menghapus data customer");
        }

        btnGrid.add(btnSave);   btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete); btnGrid.add(btnClear);
        card.add(btnGrid);

        wrap.add(card, BorderLayout.CENTER);
        return wrap;
    }

    // ── Tabel kanan ────────────────────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);

        JPanel searchRow = new JPanel(new BorderLayout());
        searchRow.setOpaque(false);
        txtSearch = styledField(false);
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari nama atau ID...");
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { loadTable(txtSearch.getText().trim()); }
        });
        searchRow.add(txtSearch, BorderLayout.CENTER);
        wrap.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Customer", "Alamat", "Telepon"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) fillForm();
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new MatteBorder(1, 1, 1, 1, C_BORDER));
        sp.getViewport().setBackground(C_WHITE);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  NUMERIC FIELD — inti validasi angka
    // ════════════════════════════════════════════════════════════════════════
    private JTextField numericField(int maxDigits) {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setForeground(C_DARK);
        setBorderNormal(f);

        f.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isDigit(c) || c == KeyEvent.VK_BACK_SPACE
                        || c == KeyEvent.VK_DELETE) {
                    if (maxDigits > 0 && Character.isDigit(c)
                            && f.getText().length() >= maxDigits) {
                        e.consume();
                        flashBorderError(f);
                    }
                } else {
                    e.consume();
                    flashBorderError(f);
                }
            }
        });

        return f;
    }

    private void setBorderNormal(JTextField f) {
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8D9CE), 1, true),
            new EmptyBorder(7, 10, 7, 10)));
    }

    private void flashBorderError(JTextField f) {
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_ERR_BD, 1, true),
            new EmptyBorder(7, 10, 7, 10)));
        f.setBackground(C_ERR_BG);

        Timer t = new Timer(600, ev -> {
            setBorderNormal(f);
            f.setBackground(C_WHITE);
        });
        t.setRepeats(false);
        t.start();
    }

    private void doSave() {
        String id     = txtId.getText().trim();
        String nama   = txtNama.getText().trim();
        String alamat = txtAlamat.getText().trim();
        String telp   = txtTelepon.getText().trim();
        if (id.isEmpty() || nama.isEmpty()) { warn("ID dan Nama Customer wajib diisi!"); return; }
        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement("INSERT INTO tb_customer VALUES(?,?,?,?)");
            ps.setString(1, id);     ps.setString(2, nama);
            ps.setString(3, alamat); ps.setString(4, telp);
            ps.executeUpdate(); ps.close();
            success("Data customer berhasil disimpan!"); clearForm(); loadTable("");
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) warn("ID Customer sudah ada!");
            else warn("Error: " + e.getMessage());
        }
    }

    private void doUpdate() {
        if (table.getSelectedRow() < 0) { warn("Pilih data yang ingin diupdate!"); return; }
        String id     = txtId.getText().trim();
        String nama   = txtNama.getText().trim();
        String alamat = txtAlamat.getText().trim();
        String telp   = txtTelepon.getText().trim();
        if (nama.isEmpty()) { warn("Nama tidak boleh kosong!"); return; }
        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(
                "UPDATE tb_customer SET nama_customer=?,alamat=?,telepon=? WHERE id_customer=?");
            ps.setString(1, nama);  ps.setString(2, alamat);
            ps.setString(3, telp);  ps.setString(4, id);
            ps.executeUpdate(); ps.close();
            success("Data customer berhasil diupdate!"); clearForm(); loadTable("");
        } catch (SQLException e) { warn("Error: " + e.getMessage()); }
    }

    private void doDelete() {
        // ── Guard keamanan: hanya admin yang boleh menghapus ────────────
        if (!"admin".equalsIgnoreCase(userLevel)) {
            warn("Anda tidak memiliki izin untuk menghapus data customer!");
            return;
        }
        if (table.getSelectedRow() < 0) { warn("Pilih data yang ingin dihapus!"); return; }
        String id = txtId.getText().trim();
        int r = JOptionPane.showConfirmDialog(this,
            "Hapus customer " + id + "?", "Konfirmasi",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement("DELETE FROM tb_customer WHERE id_customer=?");
            ps.setString(1, id); ps.executeUpdate(); ps.close();
            success("Customer berhasil dihapus!"); clearForm(); loadTable("");
        } catch (SQLException e) {
            if (e.getMessage().contains("foreign key"))
                warn("Tidak bisa hapus: customer punya data transaksi!");
            else warn("Error: " + e.getMessage());
        }
    }

    private void loadTable(String search) {
        tableModel.setRowCount(0);
        try {
            Connection c = Koneksi.getConnection();
            String sql = search.isEmpty()
                ? "SELECT * FROM tb_customer ORDER BY id_customer"
                : "SELECT * FROM tb_customer WHERE id_customer LIKE ? OR nama_customer LIKE ? ORDER BY id_customer";
            PreparedStatement ps = c.prepareStatement(sql);
            if (!search.isEmpty()) { ps.setString(1, "%"+search+"%"); ps.setString(2, "%"+search+"%"); }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_customer"), rs.getString("nama_customer"),
                    rs.getString("alamat"),       rs.getString("telepon")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) { warn("Load error: " + e.getMessage()); }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText((String) tableModel.getValueAt(row, 0));
        txtNama.setText((String) tableModel.getValueAt(row, 1));
        String alamat = (String) tableModel.getValueAt(row, 2);
        String telp   = (String) tableModel.getValueAt(row, 3);
        txtAlamat.setText(alamat != null ? alamat : "");
        txtTelepon.setText(telp  != null ? telp   : "");
        txtId.setEditable(false);
    }

    private void clearForm() {
        txtId.setText(""); txtId.setEditable(true);
        txtNama.setText(""); txtAlamat.setText(""); txtTelepon.setText("");
        setBorderNormal(txtTelepon);
        txtTelepon.setBackground(C_WHITE);
        table.clearSelection();
    }

    public void refresh() { loadTable(""); }

    // ════════════════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ════════════════════════════════════════════════════════════════════════
    private void addLbl(JPanel p, String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(C_LABEL);
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(3));
    }

    private JPanel makeCard() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_WHITE);
                g2.fill(new RoundRectangle2D.Float(1,1,getWidth()-2,getHeight()-2,14,14));
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,14,14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        return p;
    }

    private JTextField styledField(boolean numOnly) {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setForeground(C_DARK);
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8D9CE), 1, true),
            new EmptyBorder(7, 10, 7, 10)));
        return f;
    }

    private JButton accentButton(String text) {
        JButton b = new JButton(text) {
            private boolean hov = false;
            {
                setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hov=true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hov=false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? (hov ? new Color(0x7A5233) : C_ACCENT) : new Color(0xC9A98C));
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),10,10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(0, 38));
        return b;
    }

    private JButton outlineButton(String text) {
        JButton b = new JButton(text) {
            private boolean hov = false;
            {
                setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hov=true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hov=false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hov && isEnabled()) {
                    g2.setColor(C_ACCENT);
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    setForeground(Color.WHITE);
                } else {
                    g2.setColor(C_WHITE);
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    g2.setColor(new Color(0xE8D9CE));
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,8,8));
                    setForeground(isEnabled() ? C_ACCENT : new Color(0xC9A98C));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(C_ACCENT);
        b.setPreferredSize(new Dimension(0, 38));
        return b;
    }

    private JButton dangerButton(String text) {
        JButton b = new JButton(text) {
            private boolean hov = false;
            {
                setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hov=true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hov=false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) {
                    // Tampilan disabled: warna pudar
                    g2.setColor(C_WHITE);
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    g2.setColor(new Color(0xEDD9D9));
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,8,8));
                    setForeground(new Color(0xD4A0A0));
                } else if (hov) {
                    g2.setColor(new Color(0xA32D2D));
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    setForeground(Color.WHITE);
                } else {
                    g2.setColor(C_WHITE);
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    g2.setColor(new Color(0xEDD9D9));
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,8,8));
                    setForeground(new Color(0xA32D2D));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(new Color(0xA32D2D));
        b.setPreferredSize(new Dimension(0, 38));
        return b;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setForeground(C_DARK);
        t.setBackground(C_WHITE);
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(0xF5EDE4));
        t.setSelectionForeground(C_DARK);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        t.getTableHeader().setBackground(C_SOFT);
        t.getTableHeader().setForeground(C_LABEL);
        t.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        t.getTableHeader().setPreferredSize(new Dimension(0, 34));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setBackground(sel ? new Color(0xF5EDE4) : row%2==0 ? C_WHITE : C_SOFT);
                setForeground(C_DARK);
                return this;
            }
        });
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
    private void success(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }
}