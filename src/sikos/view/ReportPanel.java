package sikos.view;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sikos.config.DB;

public class ReportPanel extends JPanel {

    private final Color NAVY = new Color(31, 48, 74);
    private final Color BG = new Color(245, 247, 250);

    public JPanel reportPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        String q = "SELECT p.id_pembayaran,t.id_tagihan,k.nomor_kamar,py.nama_lengkap,p.tanggal_bayar,p.jumlah_bayar,p.metode_bayar FROM pembayaran p JOIN tagihan t ON p.id_tagihan=t.id_tagihan JOIN sewa s ON t.id_sewa=s.id_sewa JOIN kamar k ON s.id_kamar=k.id_kamar JOIN penyewa py ON s.id_penyewa=py.id_penyewa ORDER BY p.tanggal_bayar DESC";
        DefaultTableModel m = new DefaultTableModel(new String[]{"ID Bayar", "ID Tagihan", "Kamar", "Penyewa", "Tanggal", "Jumlah", "Metode"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m);
        JButton load = new JButton("Muat Laporan Pembayaran");
        load.addActionListener(e -> {
            m.setRowCount(0);
            try (Connection c = DB.getConnection(); Statement st = c.createStatement(); ResultSet r = st.executeQuery(q)) {
                while (r.next()) {
                    m.addRow(new Object[]{r.getInt(1), r.getInt(2), r.getString(3), r.getString(4), r.getDate(5), r.getBigDecimal(6), r.getString(7)});
                }
            } catch (Exception ex) {
                error(ex);
            }
        });
        p.add(new JScrollPane(t));
        p.add(load, BorderLayout.SOUTH);
        load.doClick();
        return p;
    }

    private void clear(JTextField[] f) {
        for (JTextField x : f) {
            x.setText("");
        }
    }

    private void warn(String s) {
        JOptionPane.showMessageDialog(this, s, "Informasi", JOptionPane.WARNING_MESSAGE);
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
