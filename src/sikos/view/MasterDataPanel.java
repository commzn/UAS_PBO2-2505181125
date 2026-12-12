package sikos.view;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sikos.config.DB;

public class MasterDataPanel extends JPanel {

    private final Color NAVY = new Color(31, 48, 74);
    private final Color BG = new Color(245, 247, 250);

    public JPanel crudPanel(String table) {
        String[] cols = table.equals("kamar")
                ? new String[]{"id_kamar", "nomor_kamar", "tipe_kamar", "harga_sewa", "fasilitas"}
                : new String[]{"id_penyewa", "nama_lengkap", "no_hp", "asal_instansi"};
        String[] labels = table.equals("kamar")
                ? new String[]{"Nomor kamar", "Tipe (AC/Non-AC)", "Harga sewa/bulan", "Fasilitas"}
                : new String[]{"Nama lengkap", "Nomor HP", "Asal kampus/instansi"};
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(model);
        t.setAutoCreateRowSorter(true);
        JTextField[] fields = new JTextField[labels.length];
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            fields[i] = new JTextField();
            form.add(fields[i]);
        }
        JButton add = new JButton("Tambah"), update = new JButton("Ubah"), delete = new JButton("Hapus"), reload = new JButton("Muat Ulang");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(reload);
        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        Runnable load = () -> {
            model.setRowCount(0);
            try (Connection cn = DB.getConnection(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM " + table + " ORDER BY 1 DESC")) {
                while (rs.next()) {
                    Object[] row = new Object[cols.length];
                    for (int i = 0; i < cols.length; i++) {
                        row[i] = rs.getObject(cols[i]);
                    }
                    model.addRow(row);
                }
            } catch (Exception ex) {
                error(ex);
            }
        };
        t.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && t.getSelectedRow() >= 0) {
                int r = t.convertRowIndexToModel(t.getSelectedRow());
                for (int i = 0; i < fields.length; i++) {
                    fields[i].setText(String.valueOf(model.getValueAt(r, i + 1)));
                }
            }
        });
        add.addActionListener(e -> {
            try (Connection cn = DB.getConnection()) {
                String sql = table.equals("kamar") ? "INSERT INTO kamar(nomor_kamar,tipe_kamar,harga_sewa,fasilitas) VALUES(?,?,?,?)" : "INSERT INTO penyewa(nama_lengkap,no_hp,asal_instansi) VALUES(?,?,?)";
                PreparedStatement ps = cn.prepareStatement(sql);
                for (int i = 0; i < fields.length; i++) {
                    ps.setString(i + 1, val(table, i, fields[i].getText().trim()));
                }
                ps.executeUpdate();
                clear(fields);
                load.run();
            } catch (Exception ex) {
                error(ex);
            } finally {
                resetAI(table);
            }
        });
        update.addActionListener(e -> {
            int r = t.getSelectedRow();
            if (r < 0) {
                warn("Pilih data yang akan diubah.");
                return;
            }
            int id = (int) model.getValueAt(t.convertRowIndexToModel(r), 0);
            try (Connection cn = DB.getConnection()) {
                String sql = table.equals("kamar") ? "UPDATE kamar SET nomor_kamar=?,tipe_kamar=?,harga_sewa=?,fasilitas=? WHERE id_kamar=?" : "UPDATE penyewa SET nama_lengkap=?,no_hp=?,asal_instansi=? WHERE id_penyewa=?";
                PreparedStatement ps = cn.prepareStatement(sql);
                for (int i = 0; i < fields.length; i++) {
                    ps.setString(i + 1, val(table, i, fields[i].getText().trim()));
                }
                ps.setInt(fields.length + 1, id);
                ps.executeUpdate();
                load.run();
            } catch (Exception ex) {
                error(ex);
            }
        });
        delete.addActionListener(e -> {
            int r = t.getSelectedRow();
            if (r < 0) {
                warn("Pilih data yang akan dihapus.");
                return;
            }
            int id = (int) model.getValueAt(t.convertRowIndexToModel(r), 0);
            if (JOptionPane.showConfirmDialog(this, "Hapus data terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            try (Connection cn = DB.getConnection()) {
                PreparedStatement ps = cn.prepareStatement("DELETE FROM " + table + " WHERE " + cols[0] + "=?");
                ps.setInt(1, id);
                ps.executeUpdate();
                try (Statement st = cn.createStatement()) {
                    st.executeUpdate("ALTER TABLE " + table + " AUTO_INCREMENT = 1");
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

    private void resetAI(String table) {
        try (Connection cn = DB.getConnection(); Statement st = cn.createStatement()) {
            st.executeUpdate("ALTER TABLE " + table + " AUTO_INCREMENT = 1");
        } catch (Exception ignore) {
        }
    }

    private String val(String table, int i, String v) {
        if (table.equals("kamar") && i == 0) {
            v = v.trim().toUpperCase();
            if (v.matches("\\d+")) {
                return String.format("A%02d", Integer.parseInt(v));
            }
        }
        return v;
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
