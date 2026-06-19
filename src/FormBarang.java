package tokoberkahjaya;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class FormBarang extends JPanel {

    private final int     userId;
    private final String  userLevel;
    private final boolean isAdmin;

    private JTextField        txtId, txtNama, txtSatuan, txtHarga, txtStok, txtSearch;
    private JComboBox<String> cboKategori;
    private JButton           btnSave, btnUpdate, btnDelete, btnClear;
    private JTable            table;
    private DefaultTableModel tableModel;

    // ── Warna tema Warm Latte ───────────────────────────────────────────────
    private static final Color C_BG       = new Color(0xF5EDE4);
    private static final Color C_WHITE    = Color.WHITE;
    private static final Color C_ACCENT   = new Color(0x8B5E3C);
    private static final Color C_DARK     = new Color(0x3D2108);
    private static final Color C_BORDER   = new Color(0xECDDD4);
    private static final Color C_LABEL    = new Color(0x9C7A60);
    private static final Color C_SOFT     = new Color(0xFDF7F3);
    private static final Color C_RED_BG   = new Color(0xFFE0E0);
    private static final Color C_AMBER_BG = new Color(0xFFF3CC);

    public FormBarang(int userId, String userLevel) {
        this.userId    = userId;
        this.userLevel = userLevel;
        this.isAdmin   = "admin".equals(userLevel);
        setBackground(C_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        buildUI();
        loadTable("");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BUILD UI
    // ════════════════════════════════════════════════════════════════════════
    private void addNumericFilter(JTextField field, boolean allowDecimal) {
    field.addKeyListener(new KeyAdapter() {
        @Override
        public void keyTyped(KeyEvent e) {
            char c = e.getKeyChar();
            if (Character.isDigit(c)) return;
            if (allowDecimal && (c == '.' || c == ',') 
                    && !field.getText().contains(".") 
                    && !field.getText().contains(",")) return;
            e.consume(); // blok karakter bukan angka
        }
    });
}
    
    private void buildUI() {
        // ── Header ──
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));

        JLabel title = new JLabel("Manajemen Barang");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(C_DARK);

        if (!isAdmin) {
            JLabel tag = new JLabel("  Mode Lihat Saja");
            tag.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            tag.setForeground(C_LABEL);
            JPanel lh = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            lh.setOpaque(false);
            lh.add(title); lh.add(tag);
            header.add(lh, BorderLayout.WEST);
        } else {
            header.add(title, BorderLayout.WEST);
        }
        add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildFormPanel(), buildTablePanel());
        split.setBorder(null);
        split.setDividerSize(8);
        split.setDividerLocation(360);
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

        addLbl(card, "ID Barang *");
        txtId = styledField();
        txtId.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtId.setAlignmentX(LEFT_ALIGNMENT);
        txtId.setEditable(isAdmin);
        card.add(txtId);
        card.add(Box.createVerticalStrut(10));

        addLbl(card, "Nama Barang *");
        txtNama = styledField();
        txtNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtNama.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtNama);
        card.add(Box.createVerticalStrut(10));

        // ── Kategori row: combo + tombol "+" ─────────────────────────────
        addLbl(card, "Kategori *");
        JPanel katRow = new JPanel(new BorderLayout(6, 0));
        katRow.setOpaque(false);
        katRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        katRow.setAlignmentX(LEFT_ALIGNMENT);

        cboKategori = styledCombo();
        loadKategori();
        katRow.add(cboKategori, BorderLayout.CENTER);

        // Tombol "+" hanya muncul untuk admin
        if (isAdmin) {
            JButton btnAddKat = makePlusButton();
            btnAddKat.setToolTipText("Tambah kategori baru");
            btnAddKat.addActionListener(e -> showTambahKategoriDialog());
            katRow.add(btnAddKat, BorderLayout.EAST);
        }

        card.add(katRow);
        card.add(Box.createVerticalStrut(10));

        addLbl(card, "Satuan");
        txtSatuan = styledField();
        txtSatuan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtSatuan.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtSatuan);
        card.add(Box.createVerticalStrut(10));

        addLbl(card, "Harga Jual (Rp) *");
        txtHarga = styledField();
        txtHarga.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtHarga.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtHarga);
        card.add(Box.createVerticalStrut(10));
        addNumericFilter(txtHarga, true); 

        addLbl(card, "Stok *");
        txtStok = styledField();
        txtStok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtStok.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtStok);
        card.add(Box.createVerticalStrut(18));
        addNumericFilter(txtStok, false); 

        // ── Tombol CRUD ──────────────────────────────────────────────────
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnGrid.setAlignmentX(LEFT_ALIGNMENT);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        btnSave   = accentButton("Simpan");
        btnUpdate = outlineButton("Update");
        btnDelete = dangerButton("Hapus");
        btnClear  = outlineButton("Bersihkan");

        if (!isAdmin) {
            btnSave.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
        }

        btnSave.addActionListener(e   -> doSave());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnClear.addActionListener(e  -> clearForm());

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

        // Search bar
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        txtSearch = styledField();
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari barang...");
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { loadTable(txtSearch.getText().trim()); }
        });
        searchRow.add(txtSearch, BorderLayout.CENTER);
        wrap.add(searchRow, BorderLayout.NORTH);

        // Tabel
        String[] cols = {"ID", "Nama Barang", "Kategori", "Satuan", "Harga Jual", "Stok"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) fillForm();
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? C_WHITE : C_SOFT);
                    try {
                        int stok = Integer.parseInt(tableModel.getValueAt(row, 5).toString());
                        if (stok == 0)      setBackground(C_RED_BG);
                        else if (stok <= 5) setBackground(new Color(0xFFE0E0));
                        else if (stok <= 10) setBackground(C_AMBER_BG);
                    } catch (Exception ignored) {}
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setForeground(C_DARK);
                return this;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new MatteBorder(1, 1, 1, 1, C_BORDER));
        sp.getViewport().setBackground(C_WHITE);
        wrap.add(sp, BorderLayout.CENTER);

        // Legend stok
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        legend.setOpaque(false);
        legend.add(makeLegend(new Color(0xFFE0E0), "Kritis (≤5)"));
        legend.add(makeLegend(C_AMBER_BG, "Menipis (≤10)"));
        wrap.add(legend, BorderLayout.SOUTH);

        return wrap;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  DIALOG TAMBAH KATEGORI
    // ════════════════════════════════════════════════════════════════════════
    private void showTambahKategoriDialog() {
        // ── Dialog custom ─────────────────────────────────────────────────
        JDialog dialog = new JDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            "Tambah Kategori Baru", true);
        dialog.setSize(340, 210);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel root = new JPanel();
        root.setBackground(C_BG);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel lbTitle = new JLabel("Tambah Kategori Baru");
        lbTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbTitle.setForeground(C_DARK);
        lbTitle.setAlignmentX(LEFT_ALIGNMENT);
        root.add(lbTitle);
        root.add(Box.createVerticalStrut(14));

        JLabel lbNama = new JLabel("NAMA KATEGORI");
        lbNama.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbNama.setForeground(C_LABEL);
        lbNama.setAlignmentX(LEFT_ALIGNMENT);
        root.add(lbNama);
        root.add(Box.createVerticalStrut(5));

        JTextField txtKatBaru = styledField();
        txtKatBaru.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtKatBaru.setAlignmentX(LEFT_ALIGNMENT);
        root.add(txtKatBaru);
        root.add(Box.createVerticalStrut(16));

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JButton btnBatal = outlineButton("Batal");
        JButton btnOk    = accentButton("Simpan");

        btnBatal.addActionListener(e -> dialog.dispose());
        btnOk.addActionListener(e -> {
            String nama = txtKatBaru.getText().trim();
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                    "Nama kategori tidak boleh kosong!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            doSimpanKategori(nama, dialog);
        });

        // Enter key = simpan
        txtKatBaru.addActionListener(e -> btnOk.doClick());

        btnRow.add(btnBatal);
        btnRow.add(btnOk);
        root.add(btnRow);

        dialog.setContentPane(root);
        dialog.setVisible(true);
        // Fokus otomatis ke input
        SwingUtilities.invokeLater(txtKatBaru::requestFocusInWindow);
    }

    private void doSimpanKategori(String namaKategori, JDialog dialog) {
        try {
            Connection c = Koneksi.getConnection();

            // Cek duplikat nama
            PreparedStatement psCheck = c.prepareStatement(
                "SELECT COUNT(*) FROM tb_kategori WHERE LOWER(nama_kategori)=LOWER(?)");
            psCheck.setString(1, namaKategori);
            ResultSet rsCheck = psCheck.executeQuery();
            if (rsCheck.next() && rsCheck.getInt(1) > 0) {
                JOptionPane.showMessageDialog(dialog,
                    "Kategori \"" + namaKategori + "\" sudah ada!",
                    "Duplikat", JOptionPane.WARNING_MESSAGE);
                psCheck.close();
                return;
            }
            psCheck.close();

            // Insert
            PreparedStatement ps = c.prepareStatement(
                "INSERT INTO tb_kategori (nama_kategori) VALUES(?)");
            ps.setString(1, namaKategori);
            ps.executeUpdate();
            ps.close();

            dialog.dispose();

            // Reload combo dan pilih kategori yang baru ditambahkan
            loadKategori();
            for (int i = 0; i < cboKategori.getItemCount(); i++) {
                if (cboKategori.getItemAt(i).toLowerCase().contains(namaKategori.toLowerCase())) {
                    cboKategori.setSelectedIndex(i);
                    break;
                }
            }

            JOptionPane.showMessageDialog(this,
                "✅ Kategori \"" + namaKategori + "\" berhasil ditambahkan!",
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(dialog,
                "Gagal menyimpan kategori: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  DATA LOADERS & CRUD
    // ════════════════════════════════════════════════════════════════════════
    private void loadKategori() {
        Object selected = cboKategori != null ? cboKategori.getSelectedItem() : null;
        cboKategori.removeAllItems();
        try {
            Connection c = Koneksi.getConnection();
            ResultSet rs = c.prepareStatement(
                "SELECT id_kategori, nama_kategori FROM tb_kategori ORDER BY id_kategori")
                .executeQuery();
            while (rs.next())
                cboKategori.addItem(rs.getInt("id_kategori") + " - " + rs.getString("nama_kategori"));
            rs.close();
        } catch (SQLException e) { warn("Load kategori error: " + e.getMessage()); }

        // Kembalikan pilihan sebelumnya jika ada
        if (selected != null) {
            for (int i = 0; i < cboKategori.getItemCount(); i++) {
                if (cboKategori.getItemAt(i).equals(selected.toString())) {
                    cboKategori.setSelectedIndex(i); break;
                }
            }
        }
    }

    private void loadTable(String search) {
        tableModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        try {
            Connection c = Koneksi.getConnection();
            String sql = "SELECT b.id_barang, b.nama_barang, k.nama_kategori, " +
                "b.satuan, b.harga_jual, b.stok " +
                "FROM tb_barang b JOIN tb_kategori k ON b.id_kategori=k.id_kategori" +
                (search.isEmpty() ? "" : " WHERE b.id_barang LIKE ? OR b.nama_barang LIKE ?") +
                " ORDER BY b.id_barang";
            PreparedStatement ps = c.prepareStatement(sql);
            if (!search.isEmpty()) {
                ps.setString(1, "%" + search + "%");
                ps.setString(2, "%" + search + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_barang"), rs.getString("nama_barang"),
                    rs.getString("nama_kategori"), rs.getString("satuan"),
                    nf.format(rs.getDouble("harga_jual")), rs.getInt("stok")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) { warn("Load error: " + e.getMessage()); }
    }

    private void doSave() {
        if (!isAdmin) { warn("Hanya admin yang bisa menambah barang!"); return; }
        String id   = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        String sat  = txtSatuan.getText().trim();
        if (id.isEmpty() || nama.isEmpty()) { warn("ID dan Nama wajib diisi!"); return; }
        try {
            double harga = Double.parseDouble(txtHarga.getText().trim().replace(",", "."));
            int    stok  = Integer.parseInt(txtStok.getText().trim());
            int    katId = Integer.parseInt(cboKategori.getSelectedItem().toString().split(" - ")[0]);
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(
                "INSERT INTO tb_barang VALUES(?,?,?,?,?,?)");
            ps.setString(1, id); ps.setInt(2, katId); ps.setString(3, nama);
            ps.setString(4, sat); ps.setDouble(5, harga); ps.setInt(6, stok);
            ps.executeUpdate(); ps.close();
            success("Barang berhasil disimpan!"); clearForm(); loadTable("");
        } catch (NumberFormatException e) { warn("Harga dan Stok harus angka!"); }
          catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) warn("ID Barang sudah ada!");
            else warn("Error: " + e.getMessage());
        }
    }

    private void doUpdate() {
        if (!isAdmin) { warn("Hanya admin yang bisa mengubah barang!"); return; }
        if (table.getSelectedRow() < 0) { warn("Pilih barang dahulu!"); return; }
        String id   = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) { warn("Nama tidak boleh kosong!"); return; }
        try {
            double harga = Double.parseDouble(txtHarga.getText().trim().replace(",", "."));
            int    stok  = Integer.parseInt(txtStok.getText().trim());
            int    katId = Integer.parseInt(cboKategori.getSelectedItem().toString().split(" - ")[0]);
            String sat   = txtSatuan.getText().trim();
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(
                "UPDATE tb_barang SET id_kategori=?,nama_barang=?,satuan=?,harga_jual=?,stok=? WHERE id_barang=?");
            ps.setInt(1, katId); ps.setString(2, nama); ps.setString(3, sat);
            ps.setDouble(4, harga); ps.setInt(5, stok); ps.setString(6, id);
            ps.executeUpdate(); ps.close();
            success("Barang berhasil diupdate!"); clearForm(); loadTable("");
        } catch (NumberFormatException e) { warn("Harga/Stok harus angka!"); }
          catch (SQLException e) { warn("Error: " + e.getMessage()); }
    }

    private void doDelete() {
        if (!isAdmin) { warn("Hanya admin yang bisa menghapus barang!"); return; }
        if (table.getSelectedRow() < 0) { warn("Pilih barang dahulu!"); return; }
        String id = txtId.getText().trim();
        int r = JOptionPane.showConfirmDialog(this,
            "Hapus barang " + id + "?", "Konfirmasi",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement("DELETE FROM tb_barang WHERE id_barang=?");
            ps.setString(1, id); ps.executeUpdate(); ps.close();
            success("Barang dihapus!"); clearForm(); loadTable("");
        } catch (SQLException e) {
            if (e.getMessage().contains("foreign key"))
                warn("Barang ini sudah pernah terjual, tidak bisa dihapus!");
            else warn("Error: " + e.getMessage());
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText(tableModel.getValueAt(row, 0).toString());
        txtId.setEditable(false);
        txtNama.setText(tableModel.getValueAt(row, 1).toString());
        txtSatuan.setText(tableModel.getValueAt(row, 3).toString());
        String hStr = tableModel.getValueAt(row, 4).toString()
            .replaceAll("[^0-9,]", "").replace(",", ".");
        txtHarga.setText(hStr);
        txtStok.setText(tableModel.getValueAt(row, 5).toString());
        String katName = tableModel.getValueAt(row, 2).toString();
        for (int i = 0; i < cboKategori.getItemCount(); i++) {
            if (cboKategori.getItemAt(i).contains(katName)) {
                cboKategori.setSelectedIndex(i); break;
            }
        }
    }

    private void clearForm() {
        txtId.setText(""); txtId.setEditable(isAdmin);
        txtNama.setText(""); txtSatuan.setText("");
        txtHarga.setText(""); txtStok.setText("");
        if (cboKategori.getItemCount() > 0) cboKategori.setSelectedIndex(0);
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

    /** Tombol "+" kecil di sebelah dropdown kategori */
    private JButton makePlusButton() {
        JButton b = new JButton("+") {
            private boolean hov = false;
            {
                setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setPreferredSize(new Dimension(36, 36));
                setMinimumSize(new Dimension(36, 36));
                setMaximumSize(new Dimension(36, 36));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hov=true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hov=false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hov ? C_ACCENT : new Color(0xF5EDE4));
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                g2.setColor(hov ? C_WHITE : C_ACCENT);
                g2.setStroke(new BasicStroke(hov ? 0 : 1f));
                if (!hov) g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,8,8));
                g2.dispose();
                setForeground(hov ? C_WHITE : C_ACCENT);
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 18));
        b.setForeground(C_ACCENT);
        return b;
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setForeground(C_DARK);
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8D9CE), 1, true),
            new EmptyBorder(7, 10, 7, 10)));
        return f;
    }

    private JComboBox<String> styledCombo() {
        JComboBox<String> c = new JComboBox<>();
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setBackground(C_WHITE);
        c.setPreferredSize(new Dimension(0, 36));
        return c;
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
                if (hov) {
                    g2.setColor(C_ACCENT); g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    setForeground(Color.WHITE);
                } else {
                    g2.setColor(C_WHITE); g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    g2.setColor(new Color(0xE8D9CE)); g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,8,8));
                    setForeground(C_ACCENT);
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
        JButton b = outlineButton(text);
        b.setForeground(new Color(0xA32D2D));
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
    }

    private JLabel makeLegend(Color bg, String text) {
        JLabel l = new JLabel("  " + text + "  ");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(C_DARK);
        l.setOpaque(true);
        l.setBackground(bg);
        l.setBorder(new EmptyBorder(3, 6, 3, 6));
        return l;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
    private void success(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }
}