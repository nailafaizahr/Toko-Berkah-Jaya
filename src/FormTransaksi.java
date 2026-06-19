package tokoberkahjaya;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.text.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FormTransaksi extends JPanel {

    private final int      userId;
    private final String   userLevel;
    private final Runnable onTransactionSaved;
    private final boolean  isAdmin;

    // Header fields
    private JTextField        txtNoFaktur, txtTanggal;
    private JComboBox<String> cboCust;

    // Item entry fields
    private JComboBox<String> cboBarang;
    private JTextField        txtHarga, txtJml, txtSubtotal;
    private JButton           btnAddItem, btnRemoveItem, btnSimpan, btnBatal;

    // Cart
    private JTable            cartTable;
    private DefaultTableModel cartModel;

    // Total & payment
    private JLabel     lblTotal, lblKembalian, lblStatusBayar;
    private JTextField txtUangBayar;
    private double     totalBayar   = 0;
    private double     uangDiterima = 0;

    // Lookup maps
    private final Map<String, Double> barangHarga = new LinkedHashMap<>();
    private final Map<String, String> barangId    = new LinkedHashMap<>();

    // History
    private JTable            histTable;
    private DefaultTableModel histModel;

    // ── Warna tema ──────────────────────────────────────────────────────────
    private static final Color C_BG        = new Color(0xF5EDE4);
    private static final Color C_WHITE     = Color.WHITE;
    private static final Color C_ACCENT    = new Color(0x8B5E3C);
    private static final Color C_DARK      = new Color(0x3D2108);
    private static final Color C_BORDER    = new Color(0xECDDD4);
    private static final Color C_LABEL     = new Color(0x9C7A60);
    private static final Color C_GREEN_BG  = new Color(0xEAF3DE);
    private static final Color C_GREEN_FG  = new Color(0x3B6D11);
    private static final Color C_RED_BG    = new Color(0xFCEBEB);
    private static final Color C_RED_FG    = new Color(0xA32D2D);
    private static final Color C_AMBER_BG  = new Color(0xFAEEDA);
    private static final Color C_AMBER_FG  = new Color(0x854F0B);

    // ── Nominal cepat ───────────────────────────────────────────────────────
    private static final long[] NOMINALS = {2_000, 5_000, 10_000, 20_000, 50_000, 100_000};

    public FormTransaksi(int userId, String userLevel, Runnable onTransactionSaved) {
        this.userId             = userId;
        this.userLevel          = userLevel;
        this.onTransactionSaved = onTransactionSaved;
        this.isAdmin            = "admin".equals(userLevel);
        setBackground(C_BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
        loadBarang();
        loadCust();
        generateFaktur();
        loadHistory();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BUILD UI
    // ════════════════════════════════════════════════════════════════════════
    private void buildUI() {
        JLabel title = new JLabel("Form Transaksi Penjualan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(C_DARK);
        title.setBorder(new EmptyBorder(0, 0, 14, 0));
        add(title, BorderLayout.NORTH);

        JSplitPane main = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildLeftForm(), buildRightHistory());
        main.setBorder(null);
        main.setDividerSize(8);
        main.setDividerLocation(640);
        main.setResizeWeight(0.55);
        main.setBackground(C_BG);
        add(main, BorderLayout.CENTER);
    }

    // ── LEFT PANEL ──────────────────────────────────────────────────────────
    private JPanel buildLeftForm() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setBorder(new EmptyBorder(0, 0, 0, 6));

        wrap.add(buildFakturCard());
        wrap.add(Box.createVerticalStrut(10));
        wrap.add(buildItemCard());
        wrap.add(Box.createVerticalStrut(10));
        wrap.add(buildCartSection());
        wrap.add(Box.createVerticalStrut(10));
        wrap.add(buildPaymentSection());   // ← BAGIAN BARU: uang bayar & kembalian

        JScrollPane outer = new JScrollPane(wrap);
        outer.setBorder(null);
        outer.setOpaque(false);
        outer.getViewport().setOpaque(false);
        outer.getVerticalScrollBar().setUnitIncrement(16);

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.add(outer, BorderLayout.CENTER);
        return container;
    }

    // ── Card: nomor faktur + tanggal + customer ──────────────────────────────
    private JPanel buildFakturCard() {
        JPanel card = makeCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        g.gridx=0; g.gridy=0; g.weightx=0;
        card.add(fLabel("No. Faktur"), g);
        g.gridx=1; g.weightx=1;
        txtNoFaktur = styledField();
        txtNoFaktur.setEditable(false);
        txtNoFaktur.setBackground(new Color(0xF0EAE4));
        card.add(txtNoFaktur, g);

        g.gridx=2; g.weightx=0;
        card.add(fLabel("Tanggal"), g);
        g.gridx=3; g.weightx=0.6;
        txtTanggal = styledField();
        txtTanggal.setEditable(false);
        txtTanggal.setText(LocalDate.now().toString());
        txtTanggal.setBackground(new Color(0xF0EAE4));
        card.add(txtTanggal, g);

        g.gridx=0; g.gridy=1; g.weightx=0;
        card.add(fLabel("Customer"), g);
        g.gridx=1; g.gridwidth=3; g.weightx=1;
        cboCust = styledCombo();
        card.add(cboCust, g);
        g.gridwidth=1;

        return card;
    }

    // ── Card: pilih barang ────────────────────────────────────────────────────
    private JPanel buildItemCard() {
        JPanel card = makeCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        g.gridx=0; g.gridy=0; g.weightx=0;
        card.add(fLabel("Barang"), g);
        g.gridx=1; g.gridwidth=3; g.weightx=1;
        cboBarang = styledCombo();
        cboBarang.addActionListener(e -> onBarangSelected());
        card.add(cboBarang, g);
        g.gridwidth=1;

        g.gridx=0; g.gridy=1; g.weightx=0;
        card.add(fLabel("Harga Satuan"), g);
        g.gridx=1; g.weightx=1;
        txtHarga = styledField();
        txtHarga.setEditable(false);
        txtHarga.setBackground(new Color(0xF0EAE4));
        card.add(txtHarga, g);

        g.gridx=2; g.weightx=0;
        card.add(fLabel("Jumlah"), g);
        g.gridx=3; g.weightx=0.5;
        txtJml = styledField();
        txtJml.setText("1");
        txtJml.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { calcSubtotal(); }
        });
        card.add(txtJml, g);

        g.gridx=0; g.gridy=2; g.weightx=0;
        card.add(fLabel("Subtotal"), g);
        g.gridx=1; g.gridwidth=3; g.weightx=1;
        txtSubtotal = styledField();
        txtSubtotal.setEditable(false);
        txtSubtotal.setBackground(new Color(0xF0EAE4));
        card.add(txtSubtotal, g);
        g.gridwidth=1;

        g.gridx=0; g.gridy=3; g.gridwidth=4; g.weightx=1;
        btnAddItem = accentButton("+ Tambahkan ke Keranjang");
        card.add(btnAddItem, g);
        btnAddItem.addActionListener(e -> addToCart());
        g.gridwidth=1;

        return card;
    }

    // ── Tabel keranjang ────────────────────────────────────────────────────
    private JScrollPane buildCartSection() {
        String[] cols = {"#", "ID", "Nama Barang", "Harga", "Qty", "Subtotal"};
        cartModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        styleTable(cartTable);
        cartTable.getColumnModel().getColumn(0).setMaxWidth(30);
        cartTable.getColumnModel().getColumn(1).setMaxWidth(70);

        JScrollPane sp = new JScrollPane(cartTable);
        sp.setBorder(new MatteBorder(1, 1, 1, 1, C_BORDER));
        sp.getViewport().setBackground(C_WHITE);
        sp.setPreferredSize(new Dimension(0, 150));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        return sp;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PAYMENT SECTION — fitur utama baru
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildPaymentSection() {
        JPanel outer = new JPanel();
        outer.setOpaque(false);
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // ── Total row ─────────────────────────────────────────────────────
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setBorder(new EmptyBorder(0, 0, 8, 0));
        lblTotal = new JLabel("Total: Rp 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(C_ACCENT);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionBtns.setOpaque(false);
        btnRemoveItem = outlineButton("Hapus Item");
        btnRemoveItem.addActionListener(e -> removeFromCart());
        btnBatal = outlineButton("Batal");
        btnBatal.addActionListener(e -> resetForm());
        actionBtns.add(btnRemoveItem);
        actionBtns.add(btnBatal);

        totalRow.add(lblTotal, BorderLayout.WEST);
        totalRow.add(actionBtns, BorderLayout.EAST);
        outer.add(totalRow);

        // ── Payment card ──────────────────────────────────────────────────
        JPanel payCard = makeCard();
        payCard.setLayout(new BoxLayout(payCard, BoxLayout.Y_AXIS));
        payCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Section label
        JLabel payTitle = new JLabel("Pembayaran");
        payTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        payTitle.setForeground(C_DARK);
        payTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        payTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        payCard.add(payTitle);

        // Divider
        payCard.add(makeDivider());
        payCard.add(Box.createVerticalStrut(10));

        // Nominal cepat row
        JLabel nomLabel = fLabel("Nominal Cepat");
        nomLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        payCard.add(nomLabel);
        payCard.add(Box.createVerticalStrut(6));

        JPanel nomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        nomPanel.setOpaque(false);
        nomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.of("id","ID"));
        for (long nom : NOMINALS) {
            JButton btn = nomButton("+" + nf.format(nom));
            final long val = nom;
            // Klik = TAMBAHKAN nominal ke input yang ada (bukan ganti)
            btn.addActionListener(e -> tambahNominal(val));
            nomPanel.add(btn);
        }
        // Tombol reset input ke 0
        JButton btnReset = nomButton("⌫ Reset");
        btnReset.setBackground(new Color(0xFCEBEB));
        btnReset.setForeground(C_RED_FG);
        btnReset.addActionListener(e -> {
            uangDiterima = 0;
            txtUangBayar.setText("0");
            updateKembalian();
        });
        nomPanel.add(btnReset);

        payCard.add(nomPanel);
        payCard.add(Box.createVerticalStrut(12));

        // Uang bayar input
        JPanel inputRow = new JPanel(new GridBagLayout());
        inputRow.setOpaque(false);
        inputRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(0, 0, 0, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx=0; g.weightx=0;
        inputRow.add(fLabel("Uang Diterima (Rp)"), g);

        g.gridx=1; g.weightx=1;
        txtUangBayar = styledField();
        txtUangBayar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        txtUangBayar.setForeground(C_DARK);
        txtUangBayar.setText("0");
        txtUangBayar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { onUangBayarChanged(); }
        });
        // Pilih semua teks saat klik
        txtUangBayar.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                SwingUtilities.invokeLater(() -> txtUangBayar.selectAll());
            }
        });
        inputRow.add(txtUangBayar, g);

        payCard.add(inputRow);
        payCard.add(Box.createVerticalStrut(12));
        payCard.add(makeDivider());
        payCard.add(Box.createVerticalStrut(10));

        // Kembalian display
        JPanel kembalianRow = new JPanel(new BorderLayout(12, 0));
        kembalianRow.setOpaque(false);
        kembalianRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel kembalianTitle = new JLabel("Kembalian");
        kembalianTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        kembalianTitle.setForeground(C_LABEL);

        lblKembalian = new JLabel("Rp 0") {
            @Override protected void paintComponent(Graphics g2) {
                Graphics2D g = (Graphics2D) g2.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(getBackground());
                g.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g.dispose();
                super.paintComponent(g2);
            }
        };
        lblKembalian.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblKembalian.setForeground(C_GREEN_FG);
        lblKembalian.setBackground(C_GREEN_BG);
        lblKembalian.setOpaque(false);
        lblKembalian.setBorder(new EmptyBorder(8, 16, 8, 16));
        lblKembalian.setHorizontalAlignment(SwingConstants.RIGHT);

        // Status: kurang / pas / kembalian
        lblStatusBayar = new JLabel(" ");
        lblStatusBayar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatusBayar.setForeground(C_LABEL);

        JPanel kemInfo = new JPanel();
        kemInfo.setOpaque(false);
        kemInfo.setLayout(new BoxLayout(kemInfo, BoxLayout.Y_AXIS));
        kemInfo.add(kembalianTitle);
        kemInfo.add(Box.createVerticalStrut(3));
        kemInfo.add(lblStatusBayar);

        kembalianRow.add(kemInfo, BorderLayout.WEST);
        kembalianRow.add(lblKembalian, BorderLayout.EAST);
        payCard.add(kembalianRow);
        payCard.add(Box.createVerticalStrut(14));

        // Tombol Simpan
        btnSimpan = accentButton("Simpan dan Bayar");
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSimpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnSimpan.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> doSimpan());
        payCard.add(btnSimpan);

        outer.add(payCard);
        return outer;
    }

    // ── RIGHT: history ─────────────────────────────────────────────────────
    private JPanel buildRightHistory() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 6, 0, 0));

        JLabel sec = new JLabel("Riwayat Transaksi Hari Ini");
        sec.setFont(new Font("Segoe UI", Font.BOLD, 13));
        sec.setForeground(C_DARK);
        sec.setBorder(new EmptyBorder(0, 0, 6, 0));
        wrap.add(sec, BorderLayout.NORTH);

        String[] cols = {"Faktur", "Customer", "Total", "Kasir"};
        histModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        histTable = new JTable(histModel);
        styleTable(histTable);

        JScrollPane sp = new JScrollPane(histTable);
        sp.setBorder(new MatteBorder(1,1,1,1,C_BORDER));
        sp.getViewport().setBackground(C_WHITE);
        wrap.add(sp, BorderLayout.CENTER);

        if (isAdmin) {
            JButton btnDel = dangerButton("Hapus Transaksi");
            btnDel.addActionListener(e -> doDeleteTransaction());
            JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            south.setOpaque(false);
            south.add(btnDel);
            wrap.add(south, BorderLayout.SOUTH);
        }
        return wrap;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PAYMENT LOGIC
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Tambahkan nominal ke uang yang sudah ada di input.
     * Contoh: input sudah 20.000, klik +50.000 → jadi 70.000.
     * Kasir bisa kombinasi pecahan sesuai uang fisik yang diterima.
     */
    private void tambahNominal(long nominal) {
        uangDiterima += nominal;
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.of("id","ID"));
        txtUangBayar.setText(nf.format((long) uangDiterima));
        updateKembalian();
    }

    private void onUangBayarChanged() {
        String raw = txtUangBayar.getText().replaceAll("[^0-9]", "");
        try {
            uangDiterima = raw.isEmpty() ? 0 : Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            uangDiterima = 0;
        }
        updateKembalian();
    }

    private void updateKembalian() {
        double kembalian = uangDiterima - totalBayar;
        NumberFormat nf  = NumberFormat.getIntegerInstance(Locale.of("id","ID"));

        if (totalBayar == 0) {
            // Belum ada item
            setKembalianStyle("Rp 0", C_GREEN_BG, C_GREEN_FG, "Tambahkan barang ke keranjang dulu", C_LABEL);
            btnSimpan.setEnabled(false);

        } else if (uangDiterima <= 0) {
            setKembalianStyle("—", C_AMBER_BG, C_AMBER_FG, "Masukkan uang yang diterima", C_AMBER_FG);
            btnSimpan.setEnabled(false);

        } else if (kembalian < 0) {
            // Uang kurang
            String kurang = "Rp " + nf.format((long) Math.abs(kembalian));
            setKembalianStyle("Kurang " + kurang, C_RED_BG, C_RED_FG,
                "⚠  Uang tidak cukup, kurang " + kurang, C_RED_FG);
            btnSimpan.setEnabled(false);

        } else if (kembalian == 0) {
            // Uang pas
            setKembalianStyle("Pas ✓", C_GREEN_BG, C_GREEN_FG, "✓  Uang pas, tidak ada kembalian", C_GREEN_FG);
            btnSimpan.setEnabled(true);

        } else {
            // Ada kembalian
            String kem = "Rp " + nf.format((long) kembalian);
            setKembalianStyle(kem, C_GREEN_BG, C_GREEN_FG, "Kembalikan ke customer: " + kem, C_GREEN_FG);
            btnSimpan.setEnabled(true);
        }
    }

    private void setKembalianStyle(String text, Color bg, Color fg, String statusText, Color statusFg) {
        lblKembalian.setText(text);
        lblKembalian.setBackground(bg);
        lblKembalian.setForeground(fg);
        lblStatusBayar.setText(statusText);
        lblStatusBayar.setForeground(statusFg);
        lblKembalian.repaint();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  DATA LOADERS
    // ════════════════════════════════════════════════════════════════════════
    private void loadBarang() {
        cboBarang.removeAllItems();
        barangHarga.clear(); barangId.clear();
        try {
            Connection c = Koneksi.getConnection();
            ResultSet rs = c.prepareStatement(
                "SELECT id_barang, nama_barang, harga_jual, stok FROM tb_barang WHERE stok>0 ORDER BY nama_barang")
                .executeQuery();
            while (rs.next()) {
                String key = rs.getString("nama_barang") + " [" + rs.getString("id_barang")
                    + "] (Stok: " + rs.getInt("stok") + ")";
                barangHarga.put(key, rs.getDouble("harga_jual"));
                barangId.put(key, rs.getString("id_barang"));
                cboBarang.addItem(key);
            }
            rs.close();
        } catch (SQLException e) { warn("Load barang error: " + e.getMessage()); }
    }

    private void loadCust() {
        cboCust.removeAllItems();
        try {
            Connection c = Koneksi.getConnection();
            ResultSet rs = c.prepareStatement(
                "SELECT id_customer, nama_customer FROM tb_customer ORDER BY nama_customer").executeQuery();
            while (rs.next())
                cboCust.addItem(rs.getString("id_customer") + " - " + rs.getString("nama_customer"));
            rs.close();
        } catch (SQLException e) { warn("Load customer error: " + e.getMessage()); }
    }

    private void generateFaktur() {
        String faktur = "TRX-" + LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        txtNoFaktur.setText(faktur);
    }

    private void loadHistory() {
        histModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(
                "SELECT p.no_faktur, cu.nama_customer, p.total_bayar, u.nama_lengkap " +
                "FROM tb_penjualan p " +
                "JOIN tb_customer cu ON p.id_customer=cu.id_customer " +
                "JOIN tb_user u ON p.id_user=u.id_user " +
                "WHERE DATE(p.tgl_transaksi)=CURDATE() ORDER BY p.id_jual DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                histModel.addRow(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getString("nama_customer"),
                    nf.format(rs.getDouble("total_bayar")),
                    rs.getString("nama_lengkap")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) { warn("Load history error: " + e.getMessage()); }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  EVENT HANDLERS
    // ════════════════════════════════════════════════════════════════════════
    private void onBarangSelected() {
        String sel = (String) cboBarang.getSelectedItem();
        if (sel == null) return;
        double harga = barangHarga.getOrDefault(sel, 0.0);
        txtHarga.setText(String.format("%.0f", harga));
        calcSubtotal();
    }

    private void calcSubtotal() {
        try {
            double h = Double.parseDouble(txtHarga.getText().trim().replace(",", "."));
            int    j = Integer.parseInt(txtJml.getText().trim());
            txtSubtotal.setText(String.format("%.0f", h * j));
        } catch (NumberFormatException ignored) { txtSubtotal.setText("0"); }
    }

    private void addToCart() {
        String sel = (String) cboBarang.getSelectedItem();
        if (sel == null || cboBarang.getItemCount() == 0) { warn("Pilih barang dahulu!"); return; }

        int jumlah;
        try { jumlah = Integer.parseInt(txtJml.getText().trim()); }
        catch (NumberFormatException e) { warn("Jumlah harus angka!"); return; }
        if (jumlah <= 0) { warn("Jumlah harus lebih dari 0!"); return; }

        String id    = barangId.get(sel);
        double harga = barangHarga.get(sel);

        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement("SELECT stok FROM tb_barang WHERE id_barang=?");
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int stokDb  = rs.getInt("stok");
                int cartQty = getCartQtyForBarang(id);
                if (jumlah + cartQty > stokDb) {
                    warn("⚠ Stok tidak mencukupi!\nStok tersedia: " + stokDb +
                         "\nSudah di keranjang: " + cartQty);
                    rs.close(); ps.close(); return;
                }
            }
            rs.close(); ps.close();
        } catch (SQLException e) { warn("Cek stok error: " + e.getMessage()); return; }

        double sub  = harga * jumlah;
        String nama = sel.split(" \\[")[0];
        cartModel.addRow(new Object[]{
            cartModel.getRowCount() + 1, id, nama,
            String.format("%.0f", harga), jumlah, String.format("%.0f", sub)
        });
        totalBayar += sub;
        updateTotalLabel();

        // Reset uang bayar & kembalian setiap kali keranjang berubah
        txtUangBayar.setText("0");
        uangDiterima = 0;
        updateKembalian();

        txtJml.setText("1");
        txtHarga.setText(""); txtSubtotal.setText("");
    }

    private int getCartQtyForBarang(String idBarang) {
        int total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if (idBarang.equals(cartModel.getValueAt(i, 1).toString()))
                total += Integer.parseInt(cartModel.getValueAt(i, 4).toString());
        }
        return total;
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) { warn("Pilih item yang ingin dihapus!"); return; }
        double sub = Double.parseDouble(cartModel.getValueAt(row, 5).toString());
        totalBayar -= sub;
        cartModel.removeRow(row);
        for (int i = 0; i < cartModel.getRowCount(); i++) cartModel.setValueAt(i + 1, i, 0);
        updateTotalLabel();
        uangDiterima = 0;
        txtUangBayar.setText("0");
        updateKembalian();
    }

    private void updateTotalLabel() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        lblTotal.setText("Total: " + nf.format(totalBayar));
    }

    // ── Simpan transaksi ──────────────────────────────────────────────────
    private void doSimpan() {
        if (cboCust.getSelectedItem() == null || cboCust.getItemCount() == 0) {
            warn("Pilih customer!"); return;
        }
        if (cartModel.getRowCount() == 0) { warn("Keranjang belanja kosong!"); return; }
        if (uangDiterima < totalBayar) {
            warn("Uang yang diterima kurang!\nTotal: " +
                 NumberFormat.getCurrencyInstance(Locale.of("id","ID")).format(totalBayar) +
                 "\nUang diterima: " +
                 NumberFormat.getCurrencyInstance(Locale.of("id","ID")).format(uangDiterima));
            return;
        }

        double kembalian = uangDiterima - totalBayar;
        String custId    = cboCust.getSelectedItem().toString().split(" - ")[0].trim();
        String faktur    = txtNoFaktur.getText().trim();
        String tanggal   = txtTanggal.getText().trim();

        Connection c = Koneksi.getConnection();
        try {
            c.setAutoCommit(false);

            PreparedStatement psP = c.prepareStatement(
                "INSERT INTO tb_penjualan(no_faktur,tgl_transaksi,id_customer,total_bayar,id_user) VALUES(?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            psP.setString(1, faktur);
            psP.setString(2, tanggal);
            psP.setString(3, custId);
            psP.setDouble(4, totalBayar);
            psP.setInt(5, userId);
            psP.executeUpdate();
            ResultSet keys = psP.getGeneratedKeys();
            int idJual = keys.next() ? keys.getInt(1) : 0;
            keys.close(); psP.close();

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String idBrg = cartModel.getValueAt(i, 1).toString();
                double hSat  = Double.parseDouble(cartModel.getValueAt(i, 3).toString());
                int    qty   = Integer.parseInt(cartModel.getValueAt(i, 4).toString());
                double sub   = Double.parseDouble(cartModel.getValueAt(i, 5).toString());

                PreparedStatement psD = c.prepareStatement(
                    "INSERT INTO tb_detail_penjualan(id_jual,id_barang,harga_satuan,jumlah_beli,subtotal) VALUES(?,?,?,?,?)");
                psD.setInt(1, idJual); psD.setString(2, idBrg);
                psD.setDouble(3, hSat); psD.setInt(4, qty); psD.setDouble(5, sub);
                psD.executeUpdate(); psD.close();

                PreparedStatement psU = c.prepareStatement(
                    "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ?");
                psU.setInt(1, qty); psU.setString(2, idBrg);
                psU.executeUpdate(); psU.close();
            }

            c.commit();

            // ── Struk ringkas ──
            NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
            String struk =
                "<html><div style='font-family:Segoe UI;'>" +
                "<b>Transaksi Berhasil!</b><br><br>" +
                "No. Faktur &nbsp;: <b>" + faktur + "</b><br>" +
                "Total Belanja: <b>" + nf.format(totalBayar) + "</b><br>" +
                "Uang Diterima: <b>" + nf.format(uangDiterima) + "</b><br>" +
                "<hr>" +
                "Kembalian &nbsp;&nbsp;: <b style='font-size:14pt;color:#3B6D11'>" +
                nf.format(kembalian) + "</b>" +
                "</div></html>";

            JOptionPane.showMessageDialog(this, struk, "Transaksi Berhasil",
                JOptionPane.INFORMATION_MESSAGE);

            resetForm();
            loadHistory();
            if (onTransactionSaved != null) onTransactionSaved.run();

        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) {}
            warn("Transaksi gagal: " + e.getMessage());
        } finally {
            try { c.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    // ── Hapus transaksi (admin only) ──────────────────────────────────────
    private void doDeleteTransaction() {
        if (!isAdmin) { warn("Hanya admin yang bisa menghapus transaksi!"); return; }
        int row = histTable.getSelectedRow();
        if (row < 0) { warn("Pilih transaksi yang ingin dihapus!"); return; }
        String faktur = histModel.getValueAt(row, 0).toString();
        int r = JOptionPane.showConfirmDialog(this,
            "Hapus transaksi " + faktur + "?\nStok barang akan dikembalikan.",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;

        Connection c = Koneksi.getConnection();
        try {
            c.setAutoCommit(false);
            PreparedStatement psGet = c.prepareStatement(
                "SELECT d.id_barang, d.jumlah_beli FROM tb_detail_penjualan d " +
                "JOIN tb_penjualan p ON d.id_jual=p.id_jual WHERE p.no_faktur=?");
            psGet.setString(1, faktur);
            ResultSet rs = psGet.executeQuery();
            while (rs.next()) {
                PreparedStatement psUp = c.prepareStatement(
                    "UPDATE tb_barang SET stok=stok+? WHERE id_barang=?");
                psUp.setInt(1, rs.getInt("jumlah_beli"));
                psUp.setString(2, rs.getString("id_barang"));
                psUp.executeUpdate(); psUp.close();
            }
            rs.close(); psGet.close();

            PreparedStatement psDel = c.prepareStatement(
                "DELETE FROM tb_penjualan WHERE no_faktur=?");
            psDel.setString(1, faktur);
            psDel.executeUpdate(); psDel.close();

            c.commit();
            JOptionPane.showMessageDialog(this,
                "Transaksi dihapus & stok dikembalikan.", "Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
            loadHistory(); loadBarang();
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ignored) {}
            warn("Hapus gagal: " + e.getMessage());
        } finally {
            try { c.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    // ── Reset form ────────────────────────────────────────────────────────
    private void resetForm() {
        cartModel.setRowCount(0);
        totalBayar = 0;
        uangDiterima = 0;
        updateTotalLabel();
        generateFaktur();
        txtJml.setText("1");
        txtHarga.setText(""); txtSubtotal.setText("");
        txtUangBayar.setText("0");
        updateKembalian();
        if (cboCust.getItemCount() > 0) cboCust.setSelectedIndex(0);
        if (cboBarang.getItemCount() > 0) cboBarang.setSelectedIndex(0);
        loadBarang();
    }

    public void refresh() {
        loadBarang();
        loadCust();
        loadHistory();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  UI HELPERS (inline — tidak bergantung Theme.java eksternal)
    // ════════════════════════════════════════════════════════════════════════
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
        p.setBorder(new EmptyBorder(14, 14, 14, 14));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private JSeparator makeDivider() {
        JSeparator s = new JSeparator();
        s.setForeground(C_BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    private JLabel fLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(new Color(0x9C7A60));
        return l;
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setForeground(C_DARK);
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0xE8D9CE), 1, true),
            new EmptyBorder(7, 10, 7, 10)
        ));
        f.setPreferredSize(new Dimension(0, 36));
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
        b.setPreferredSize(new Dimension(0, 40));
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
                    g2.setColor(C_ACCENT);
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    setForeground(Color.WHITE);
                } else {
                    g2.setColor(C_WHITE);
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                    g2.setColor(new Color(0xE8D9CE));
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,8,8));
                    setForeground(C_ACCENT);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(C_ACCENT);
        b.setPreferredSize(new Dimension(0, 36));
        return b;
    }

    private JButton dangerButton(String text) {
        JButton b = outlineButton(text);
        b.setForeground(new Color(0xA32D2D));
        return b;
    }

    /** Tombol nominal cepat (kecil, rounded) */
    private JButton nomButton(String text) {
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
                g2.setColor(hov ? C_ACCENT : getBackground());
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),20,20));
                if (!hov) {
                    g2.setColor(new Color(0xDDC9BC));
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,20,20));
                }
                g2.dispose();
                if (hov) setForeground(Color.WHITE);
                else     setForeground(getForeground());
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setForeground(C_ACCENT);
        b.setBackground(new Color(0xFDF7F3));
        b.setBorder(new EmptyBorder(5, 10, 5, 10));
        return b;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setForeground(C_DARK);
        t.setBackground(C_WHITE);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0,0));
        t.setSelectionBackground(new Color(0xF5EDE4));
        t.setSelectionForeground(C_DARK);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        t.getTableHeader().setBackground(new Color(0xFDF7F3));
        t.getTableHeader().setForeground(new Color(0x9C7A60));
        t.getTableHeader().setBorder(new MatteBorder(0,0,1,0,C_BORDER));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                setBorder(new EmptyBorder(0,12,0,12));
                setBackground(sel ? new Color(0xF5EDE4)
                    : row%2==0 ? C_WHITE : new Color(0xFDF7F3));
                setForeground(C_DARK);
                return this;
            }
        });
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        return g;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}