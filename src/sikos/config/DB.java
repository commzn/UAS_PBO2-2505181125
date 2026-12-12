package sikos.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DB {

    private static final String URL = "jdbc:mysql://localhost:3306/sikos_db?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "";

    private DB() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL Connector/J belum ditambahkan ke Libraries project.", ex);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /**
     * Menyesuaikan AUTO_INCREMENT agar lanjut dari ID terbesar yang ada (data
     * terhapus dianggap hilang).
     */
    public static void resetAutoIncrement(String table) {
        try (Connection c = getConnection(); java.sql.Statement st = c.createStatement()) {
            st.executeUpdate("ALTER TABLE " + table + " AUTO_INCREMENT = 1");
        } catch (Exception ignore) {
        }
    }
}
