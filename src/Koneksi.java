package tokoberkahjaya;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB   = "db_toko_berkah";
    private static final String USER = "root";
    private static final String PASS = "";

    private static final String URL  =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB
        + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    private static Connection conn = null;

    /** Returns (or creates) the single shared Connection. */
    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(URL, USER, PASS);
            }
        } catch (ClassNotFoundException e) {
            showError("Driver MySQL tidak ditemukan!\n"
                    + "Pastikan file mysql-connector-j-*.jar sudah ada di classpath.\n"
                    + e.getMessage());
        } catch (SQLException e) {
            showError("Gagal terhubung ke database!\n"
                    + "Host : " + HOST + ":" + PORT + "\n"
                    + "DB   : " + DB   + "\n"
                    + "Error: " + e.getMessage());
        }
        return conn;
    }

    /** Re-opens connection (useful after a disconnect). */
    public static Connection reconnect() {
        conn = null;
        return getConnection();
    }

    public static void close() {
        try { if (conn != null && !conn.isClosed()) conn.close(); }
        catch (SQLException ignored) {}
        finally { conn = null; }
    }

    private static void showError(String msg) {
        javax.swing.JOptionPane.showMessageDialog(null,
            msg, "Koneksi Error",
            javax.swing.JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }
}
