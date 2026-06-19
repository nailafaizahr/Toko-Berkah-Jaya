package tokoberkahjaya;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

public class FormLaporan extends JPanel {

    private final int    userId;
    private final String userLevel;

    private JTextField txtDari, txtSampai;
    private JButton    btnFilter, btnReset;
    private JTable     tableLaporan;
    private DefaultTableModel lapModel;
    private JLabel     lblSummary;

    public FormLaporan(int userId, String userLevel) {
        this.userId    = userId;
        this.userLevel = userLevel;
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
        // default: this month
        txtDari.setText(LocalDate.now().withDayOfMonth(1).toString());
        txtSampai.setText(LocalDate.now().toString());
        loadLaporan();
    }

    private void buildUI() {
        // ── Header ──
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("📊  Laporan Penjualan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Theme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // ── Filter card ──
        JPanel filterCard = Theme.card();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));

        filterCard.add(fLabel("Dari:"));
        txtDari = Theme.styledField();
        txtDari.setPreferredSize(new Dimension(120, 34));
        txtDari.setToolTipText("Format: YYYY-MM-DD");
        filterCard.add(txtDari);

        filterCard.add(fLabel("Sampai:"));
        txtSampai = Theme.styledField();
        txtSampai.setPreferredSize(new Dimension(120, 34));
        txtSampai.setToolTipText("Format: YYYY-MM-DD");
        filterCard.add(txtSampai);

        btnFilter = Theme.primaryButton("Tampilkan");
        btnFilter.addActionListener(e -> loadLaporan());
        filterCard.add(btnFilter);

        btnReset = Theme.secondaryButton("Reset");
        btnReset.addActionListener(e -> {
            txtDari.setText(LocalDate.now().withDayOfMonth(1).toString());
            txtSampai.setText(LocalDate.now().toString());
            loadLaporan();
        });
        filterCard.add(btnReset);

        // Quick-date buttons
        JButton btnHari = quickBtn("Hari Ini");
        btnHari.addActionListener(e -> {
            String today = LocalDate.now().toString();
            txtDari.setText(today); txtSampai.setText(today); loadLaporan();
        });
        JButton btnMinggu = quickBtn("Minggu Ini");
        btnMinggu.addActionListener(e -> {
            LocalDate mon = LocalDate.now().with(DayOfWeek.MONDAY);
            txtDari.setText(mon.toString());
            txtSampai.setText(LocalDate.now().toString());
            loadLaporan();
        });
        JButton btnBulan = quickBtn("Bulan Ini");
        btnBulan.addActionListener(e -> {
            txtDari.setText(LocalDate.now().withDayOfMonth(1).toString());
            txtSampai.setText(LocalDate.now().toString());
            loadLaporan();
        });
        filterCard.add(Box.createHorizontalStrut(8));
        filterCard.add(btnHari);
        filterCard.add(btnMinggu);
        filterCard.add(btnBulan);

        add(filterCard, BorderLayout.NORTH);

        // ── Summary strip ──
        lblSummary = new JLabel(" ");
        lblSummary.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSummary.setForeground(Theme.ACCENT);
        lblSummary.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        // ── Table ──
        String[] cols = {"No. Faktur", "Tanggal", "Customer", "Barang", "Qty", "Subtotal", "Total Faktur", "Kasir"};
        lapModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableLaporan = new JTable(lapModel);
        Theme.styleTable(tableLaporan);
        tableLaporan.setAutoCreateRowSorter(true);

        JScrollPane sp = Theme.styledScroll(tableLaporan);

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setOpaque(false);
        center.add(lblSummary, BorderLayout.NORTH);
        center.add(sp, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private void loadLaporan() {
        lapModel.setRowCount(0);
        String dari   = txtDari.getText().trim();
        String sampai = txtSampai.getText().trim();

        if (dari.isEmpty() || sampai.isEmpty()) {
            warn("Tanggal dari dan sampai wajib diisi!"); return;
        }

        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id","ID"));
        double grandTotal = 0;
        int    txCount    = 0;
        Set<String> fakturSet = new HashSet<>();

        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(
                "SELECT p.no_faktur, p.tgl_transaksi, cu.nama_customer, " +
                "       b.nama_barang, d.jumlah_beli, d.subtotal, p.total_bayar, u.nama_lengkap " +
                "FROM tb_penjualan p " +
                "JOIN tb_customer cu       ON p.id_customer  = cu.id_customer " +
                "JOIN tb_detail_penjualan d ON p.id_jual       = d.id_jual " +
                "JOIN tb_barang b           ON d.id_barang     = b.id_barang " +
                "JOIN tb_user u             ON p.id_user       = u.id_user " +
                "WHERE DATE(p.tgl_transaksi) BETWEEN ? AND ? " +
                "ORDER BY p.tgl_transaksi DESC, p.no_faktur");
            ps.setString(1, dari);
            ps.setString(2, sampai);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String faktur = rs.getString("no_faktur");
                double sub    = rs.getDouble("subtotal");
                double total  = rs.getDouble("total_bayar");

                lapModel.addRow(new Object[]{
                    faktur,
                    rs.getString("tgl_transaksi"),
                    rs.getString("nama_customer"),
                    rs.getString("nama_barang"),
                    rs.getInt("jumlah_beli"),
                    nf.format(sub),
                    nf.format(total),
                    rs.getString("nama_lengkap")
                });

                grandTotal += sub;
                fakturSet.add(faktur);
            }
            txCount = fakturSet.size();
            rs.close(); ps.close();
        } catch (SQLException e) { warn("Load laporan error: "+e.getMessage()); return; }

        lblSummary.setText(String.format(
            "  %d Transaksi  |  %d Item Terjual  |  Total Pendapatan: %s",
            txCount, lapModel.getRowCount(), nf.format(grandTotal)));
    }

    private JButton quickBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.FONT_SMALL);
        b.setForeground(Theme.ACCENT);
        b.setBackground(new Color(0xFFF0E8));
        b.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundedLineBorder(Theme.ACCENT_LIGHT, 1, 6),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel fLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_LABEL);
        l.setForeground(Theme.TEXT_SECONDARY);
        return l;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
