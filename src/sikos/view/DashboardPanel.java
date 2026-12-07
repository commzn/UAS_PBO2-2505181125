package sikos.view;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import sikos.config.DB;

public class DashboardPanel extends JPanel {
    private final Color NAVY = new Color(31, 48, 74);
    private final Color BG = new Color(245, 247, 250);
    private final JLabel[] values = new JLabel[4];

    public DashboardPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel heading = new JLabel("Ringkasan Operasional");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.setOpaque(false);

        String[] labels = {
            "Total Kamar", "Kamar Terisi", "Kamar Kosong", "Pemasukan Bulan Ini"
        };
        for (int i = 0; i < labels.length; i++) {
            cards.add(metricCard(labels[i], i));
        }

        JTextArea info = new JTextArea(
            "Selamat datang di SIKOS.\\nGunakan menu di atas untuk mengelola kamar, penyewa, penyewaan, tagihan, pembayaran, dan laporan."
        );
        info.setEditable(false);
        info.setOpaque(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 15));

        add(heading, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);
        add(info, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel metricCard(String label, int index) {
        JPanel card = new JPanel(new BorderLayout(5, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 236)),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel(label);
        title.setForeground(new Color(90, 100, 115));

        values[index] = new JLabel("...");
        values[index].setFont(new Font("SansSerif", Font.BOLD, 25));
        values[index].setForeground(NAVY);

        card.add(title, BorderLayout.NORTH);
        card.add(values[index], BorderLayout.CENTER);
        return card;
    }

    // Dipanggil setiap kali Dashboard dibuka atau tombol Refresh ditekan.
    public void refresh() {
        String[] queries = {
            "SELECT COUNT(*) FROM kamar",
            "SELECT COUNT(DISTINCT id_kamar) FROM sewa WHERE status_sewa='Aktif'",
            "SELECT COUNT(*) FROM kamar k WHERE NOT EXISTS " +
                "(SELECT 1 FROM sewa s WHERE s.id_kamar=k.id_kamar AND s.status_sewa='Aktif')",
            "SELECT COALESCE(SUM(jumlah_bayar),0) FROM pembayaran " +
                "WHERE MONTH(tanggal_bayar)=MONTH(CURDATE()) AND YEAR(tanggal_bayar)=YEAR(CURDATE())"
        };

        for (int i = 0; i < queries.length; i++) {
            try (Connection cn = DB.getConnection();
                 Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(queries[i])) {
                if (rs.next()) {
                    if (i == 3) {
                        values[i].setText("Rp " + String.format("%,.0f", rs.getDouble(1)));
                    } else {
                        values[i].setText(rs.getString(1));
                    }
                }
            } catch (Exception ex) {
                values[i].setText("N/A");
                values[i].setToolTipText(ex.getMessage());
            }
        }
    }
}
