package sikos.view;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sikos.config.DB;

public class RentalPanel extends JPanel {

    private final Color NAVY = new Color(31, 48, 74);
    private final Color BG = new Color(245, 247, 250);

    public JPanel rentalPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        DefaultTableModel m = new DefaultTableModel(new String[]{"ID", "Kamar", "Penyewa", "Masuk", "Keluar", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m);
        JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
        JTextField room = new JTextField(), tenant = new JTextField(), in = new JTextField(LocalDate.now().toString());
        f.add(new JLabel("Nomor Kamar"));
        f.add(room);
        f.add(new JLabel("ID Penyewa"));
        f.add(tenant);
        f.add(new JLabel("Tanggal masuk (YYYY-MM-DD)"));
        f.add(in);
        JButton add = new JButton("Catat Penyewaan"), checkout = new JButton("Check-out"), reload = new JButton("Muat Ulang");
        JPanel b = new JPanel();
        b.add(add);
        b.add(checkout);
        b.add(reload);
        JPanel s = new JPanel(new BorderLayout());
        s.add(f);
        s.add(b, BorderLayout.SOUTH);
        p.add(new JScrollPane(t));
        p.add(s, BorderLayout.SOUTH);
        Runnable load = () -> {
            m.setRowCount(0);
            String q = "SELECT s.id_sewa,k.nomor_kamar,p.nama_lengkap,s.tanggal_masuk,s.tanggal_keluar,s.status_sewa FROM sewa s JOIN kamar k ON s.id_kamar=k.id_kamar JOIN penyewa p ON s.id_penyewa=p.id_penyewa ORDER BY s.id_sewa DESC";
            try (Connection c = DB.getConnection(); Statement st = c.createStatement(); ResultSet r = st.executeQuery(q)) {
                while (r.next()) {
                    m.addRow(new Object[]{r.getInt(1), r.getString(2), r.getString(3), r.getDate(4), r.getDate(5), r.getString(6)});
                }
            } catch (Exception ex) {
                error(ex);
            }
        };
        add.addActionListener(e -> {
            try {
                String nomor = room.getText().trim();
                int pi = Integer.parseInt(tenant.getText().trim());
                LocalDate d = LocalDate.parse(in.getText().trim());
                DB.resetAutoIncrement("sewa");
                try (Connection c = DB.getConnection()) {
                    int ki = -1, cnt = 0;
                    try (Statement ks = c.createStatement(); ResultSet kr = ks.executeQuery("SELECT id_kamar,nomor_kamar FROM kamar")) {
                        boolean onlyDigits = nomor.matches("\\d+");
                        String want = nomor.replaceFirst("^0+(?!$)", "");
                        while (kr.next()) {
                            String nk = kr.getString(2);
                            if (nk.equalsIgnoreCase(nomor)) {
                                ki = kr.getInt(1);
                                cnt = 1;
                                break;
                            }
                            String nd = nk.replaceAll("\\D", "").replaceFirst("^0+(?!$)", "");
                            if (onlyDigits && !nd.isEmpty() && nd.equals(want)) {
                                ki = kr.getInt(1);
                                cnt++;
                            }
                        }
                    }
                    if (cnt == 0) {
                        throw new SQLException("Nomor kamar " + nomor + " tidak ditemukan.");
                    }
                    if (cnt > 1) {
                        throw new SQLException("Nomor " + nomor + " cocok dengan lebih dari satu kamar, ketik lengkap (contoh A04).");
                    }
                    c.setAutoCommit(false);
                    try (PreparedStatement check = c.prepareStatement("SELECT COUNT(*) FROM sewa WHERE id_kamar=? AND status_sewa='Aktif'")) {
                        check.setInt(1, ki);
                        ResultSet r = check.executeQuery();
                        r.next();
                        if (r.getInt(1) > 0) {
                            throw new SQLException("Kamar masih ditempati.");
                        }
                    }
                    try (PreparedStatement check = c.prepareStatement("SELECT COUNT(*) FROM sewa WHERE id_penyewa=? AND status_sewa='Aktif'")) {
                        check.setInt(1, pi);
                        ResultSet r = check.executeQuery();
                        r.next();
                        if (r.getInt(1) > 0) {
                            throw new SQLException("Penyewa masih memiliki sewa aktif.");
                        }
                    }
                    PreparedStatement ps = c.prepareStatement("INSERT INTO sewa(id_kamar,id_penyewa,tanggal_masuk) VALUES(?,?,?)");
                    ps.setInt(1, ki);
                    ps.setInt(2, pi);
                    ps.setDate(3, Date.valueOf(d));
                    ps.executeUpdate();
                    c.commit();
                }
                load.run();
            } catch (Exception ex) {
                error(ex);
            }
        });
        checkout.addActionListener(e -> {
            int r = t.getSelectedRow();
            if (r < 0) {
                warn("Pilih penyewaan.");
                return;
            }
            int id = (int) m.getValueAt(r, 0);
            try (Connection c = DB.getConnection()) {
                PreparedStatement ps = c.prepareStatement("UPDATE sewa SET tanggal_keluar=?,status_sewa='Selesai' WHERE id_sewa=?");
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ps.setInt(2, id);
                ps.executeUpdate();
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
