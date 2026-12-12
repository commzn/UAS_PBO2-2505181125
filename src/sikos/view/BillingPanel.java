package sikos.view;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sikos.config.DB;
import sikos.controller.TagihanController;

public class BillingPanel extends JPanel {

    private final Color NAVY = new Color(31, 48, 74);
    private final Color BG = new Color(245, 247, 250);

    public JPanel billingPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        DefaultTableModel m = new DefaultTableModel(new String[]{"ID", "ID Sewa", "Bulan", "Jumlah", "Jatuh Tempo", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m);
        JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
        JTextField id = new JTextField(), month = new JTextField(YearMonth.now().toString());
        f.add(new JLabel("ID Sewa"));
        f.add(id);
        f.add(new JLabel("Bulan tagihan (YYYY-MM)"));
        f.add(month);
        JButton create = new JButton("Buat Tagihan"), reload = new JButton("Muat Ulang");
        JPanel b = new JPanel();
        b.add(create);
        b.add(reload);
        JPanel s = new JPanel(new BorderLayout());
        s.add(f);
        s.add(b, BorderLayout.SOUTH);
        p.add(new JScrollPane(t));
        p.add(s, BorderLayout.SOUTH);
        Runnable load = () -> {
            m.setRowCount(0);
            String q = "SELECT id_tagihan,id_sewa,DATE_FORMAT(bulan_tagihan,'%Y-%m'),jumlah_tagihan,tanggal_jatuh_tempo,status_tagihan FROM tagihan ORDER BY id_tagihan DESC";
            try (Connection c = DB.getConnection(); Statement st = c.createStatement(); ResultSet r = st.executeQuery(q)) {
                while (r.next()) {
                    m.addRow(new Object[]{r.getInt(1), r.getInt(2), r.getString(3), r.getBigDecimal(4), r.getDate(5), r.getString(6)});
                }
            } catch (Exception ex) {
                error(ex);
            }
        };
        create.addActionListener(e -> {
            try {
                int sid = Integer.parseInt(id.getText().trim());
                YearMonth ym = YearMonth.parse(month.getText().trim());
                DB.resetAutoIncrement("tagihan");
                try (Connection c = DB.getConnection()) {
                    PreparedStatement q = c.prepareStatement("SELECT s.tanggal_masuk,s.status_sewa,k.harga_sewa FROM sewa s JOIN kamar k ON s.id_kamar=k.id_kamar WHERE s.id_sewa=?");
                    q.setInt(1, sid);
                    ResultSet r = q.executeQuery();
                    if (!r.next()) {
                        throw new SQLException("ID sewa tidak ditemukan.");
                    }
                    if (!"Aktif".equals(r.getString("status_sewa"))) {
                        throw new SQLException("Sewa sudah selesai.");
                    }
                    LocalDate masuk = r.getDate("tanggal_masuk").toLocalDate();
                    LocalDate due = TagihanController.hitungTanggalJatuhTempo(masuk, ym);
                    PreparedStatement ps = c.prepareStatement("INSERT INTO tagihan(id_sewa,bulan_tagihan,jumlah_tagihan,tanggal_jatuh_tempo) VALUES(?,?,?,?)");
                    ps.setInt(1, sid);
                    ps.setDate(2, Date.valueOf(ym.atDay(1)));
                    ps.setBigDecimal(3, r.getBigDecimal("harga_sewa"));
                    ps.setDate(4, Date.valueOf(due));
                    ps.executeUpdate();
                }
                load.run();
            } catch (Exception ex) {
                error(ex);
            }
        });
        reload.addActionListener(e -> load.run());
        load.run();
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
