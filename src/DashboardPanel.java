package tokoberkahjaya;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;
import java.sql.*;
import java.text.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DashboardPanel extends JPanel {

    private final int    userId;
    private final String userLevel;

    public DashboardPanel(int userId, String userLevel) {
        this.userId    = userId;
        this.userLevel = userLevel;
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        int hour = LocalDateTime.now().getHour();
        String greeting = hour < 12 ? "Selamat Pagi"
                        : hour < 17 ? "Selamat Siang"
                        : "Selamat Sore";

        JLabel lbGreet = new JLabel(greeting + "");
        lbGreet.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lbGreet.setForeground(Theme.TEXT_PRIMARY);

        // Ganti SimpleDateFormat + new Locale(...) ke DateTimeFormatter
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.of("id", "ID"));
        JLabel lbDate = new JLabel(LocalDateTime.now().format(dtf));
        lbDate.setFont(Theme.FONT_BODY);
        lbDate.setForeground(Theme.TEXT_MUTED);

        JPanel leftH = new JPanel(new GridLayout(2,1,0,2));
        leftH.setOpaque(false);
        leftH.add(lbGreet);
        leftH.add(lbDate);
        header.add(leftH, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // ── Center scroll ────────────────────────────────────────────────────
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // stat cards row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        long[] stats = fetchStats();
        statsRow.add(makeStatCard("💰", "Pendapatan Hari Ini",
            "Rp " + formatMoney(stats[0]), Theme.ACCENT));
        statsRow.add(makeStatCard("🧾", "Transaksi Hari Ini",
            String.valueOf(stats[1]) + " Transaksi", Theme.SUCCESS));
        statsRow.add(makeStatCard("📦", "Total Barang",
            String.valueOf(stats[2]) + " Item", Theme.INFO));
        statsRow.add(makeStatCard("👤", "Total Customer",
            String.valueOf(stats[3]) + " Pelanggan", Theme.WARNING));

        center.add(statsRow);
        center.add(Box.createVerticalStrut(22));

        // low stock alert
        JPanel alertSection = buildLowStockAlert();
        center.add(alertSection);
        center.add(Box.createVerticalStrut(22));

        // recent transactions
        JPanel recentTx = buildRecentTransactions();
        center.add(recentTx);

        JScrollPane scroll = new JScrollPane(center);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUI(new Theme.ThinScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel makeStatCard(String icon, String title, String value, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // shadow
                g2.setColor(new Color(0,0,0,15));
                g2.fill(new RoundRectangle2D.Float(3, 4, getWidth()-3, getHeight()-3, 16, 16));
                // card
                g2.setColor(Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-3, getHeight()-4, 16, 16));
                // accent bar top
                g2.setColor(accent);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-3, 5, 4, 4));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 14, 18));

        JLabel lbIcon = new JLabel(icon);
        lbIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        lbIcon.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbTitle = new JLabel(title);
        lbTitle.setFont(Theme.FONT_SMALL);
        lbTitle.setForeground(Theme.TEXT_MUTED);
        lbTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbValue = new JLabel(value);
        lbValue.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lbValue.setForeground(Theme.TEXT_PRIMARY);
        lbValue.setAlignmentX(LEFT_ALIGNMENT);

        card.add(lbIcon);
        card.add(Box.createVerticalStrut(8));
        card.add(lbTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(lbValue);
        return card;
    }

    private JPanel buildLowStockAlert() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JLabel lbSec = Theme.sectionLabel("Stok Menipis (≤ 10)");
        lbSec.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        panel.add(lbSec, BorderLayout.NORTH);

        String[] cols = {"ID Barang", "Nama Barang", "Stok", "Satuan"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(
                "SELECT id_barang, nama_barang, stok, satuan FROM tb_barang WHERE stok <= 10 ORDER BY stok ASC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_barang"),
                    rs.getString("nama_barang"),
                    rs.getInt("stok"),
                    rs.getString("satuan")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) {
            model.addRow(new Object[]{"--","Error: "+e.getMessage(),"--","--"});
        }

        JTable table = new JTable(model);
        Theme.styleTable(table);
        JScrollPane sp = Theme.styledScroll(table);
        sp.setPreferredSize(new Dimension(0, 130));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        if (model.getRowCount() == 0) {
            JLabel ok = new JLabel("Semua stok barang mencukupi.");
            ok.setFont(Theme.FONT_BODY);
            ok.setForeground(Theme.SUCCESS);
            ok.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            panel.add(ok, BorderLayout.CENTER);
        } else {
            panel.add(sp, BorderLayout.CENTER);
        }
        return panel;
    }

    private JPanel buildRecentTransactions() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JLabel lbSec = Theme.sectionLabel("Transaksi Terbaru");
        lbSec.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        panel.add(lbSec, BorderLayout.NORTH);

        String[] cols = {"No. Faktur", "Tanggal", "Customer", "Total", "Kasir"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

        try {
            Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(
                "SELECT p.no_faktur, p.tgl_transaksi, cu.nama_customer, p.total_bayar, u.nama_lengkap " +
                "FROM tb_penjualan p " +
                "JOIN tb_customer cu ON p.id_customer=cu.id_customer " +
                "JOIN tb_user u ON p.id_user=u.id_user " +
                "ORDER BY p.id_jual DESC LIMIT 10");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getString("tgl_transaksi"),
                    rs.getString("nama_customer"),
                    nf.format(rs.getDouble("total_bayar")),
                    rs.getString("nama_lengkap")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) {
            model.addRow(new Object[]{"--","--","Error: "+e.getMessage(),"--","--"});
        }

        JTable table = new JTable(model);
        Theme.styleTable(table);
        JScrollPane sp = Theme.styledScroll(table);
        sp.setPreferredSize(new Dimension(0, 220));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private long[] fetchStats() {
        long[] r = {0, 0, 0, 0};
        try {
            Connection c = Koneksi.getConnection();
            // today revenue
            PreparedStatement ps = c.prepareStatement(
                "SELECT COALESCE(SUM(total_bayar),0) FROM tb_penjualan WHERE DATE(tgl_transaksi)=CURDATE()");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) r[0] = rs.getLong(1);
            rs.close(); ps.close();
            // today tx count
            ps = c.prepareStatement(
                "SELECT COUNT(*) FROM tb_penjualan WHERE DATE(tgl_transaksi)=CURDATE()");
            rs = ps.executeQuery();
            if (rs.next()) r[1] = rs.getLong(1);
            rs.close(); ps.close();
            // total barang
            ps = c.prepareStatement("SELECT COUNT(*) FROM tb_barang");
            rs = ps.executeQuery();
            if (rs.next()) r[2] = rs.getLong(1);
            rs.close(); ps.close();
            // total customer
            ps = c.prepareStatement("SELECT COUNT(*) FROM tb_customer");
            rs = ps.executeQuery();
            if (rs.next()) r[3] = rs.getLong(1);
            rs.close(); ps.close();
        } catch (SQLException e) {
            System.err.println("Dashboard stats error: " + e.getMessage());
        }
        return r;
    }

    private String formatMoney(long val) {
        return String.format("%,d", val).replace(',', '.');
    }
}