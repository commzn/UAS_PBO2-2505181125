package sikos.view;

import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sikos.config.DB;

public class NotificationPanel extends JPanel {

    // Variabel tanggal simulasi dan komponennya
    private LocalDate tanggalSimulasi = LocalDate.now();
    private JTextField txtTanggalSimulasi;
    private JButton btnCekNotifikasi;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID Tagihan", "Kamar", "Penyewa", "Periode",
                "Jatuh Tempo", "Sisa Hari", "Jumlah", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel("Memuat notifikasi...");

    public NotificationPanel() {

        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(244, 247, 251));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // Input tanggal simulasi
        txtTanggalSimulasi = new JTextField(10);
        txtTanggalSimulasi.setText(LocalDate.now().toString());

        btnCekNotifikasi = new JButton("Cek Notifikasi");

        btnCekNotifikasi.addActionListener(e -> {
            try {
                tanggalSimulasi = LocalDate.parse(
                        txtTanggalSimulasi.getText().trim()
                );

                loadNotifikasi(tanggalSimulasi);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Format tanggal harus YYYY-MM-DD"
                );
            }
        });

        // Panel simulasi
        JPanel panelSimulasi = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        panelSimulasi.add(new JLabel("Tanggal Simulasi:"));
        panelSimulasi.add(txtTanggalSimulasi);
        panelSimulasi.add(btnCekNotifikasi);

        // Judul
        JLabel title = new JLabel("Notifikasi Jatuh Tempo");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(new Color(28, 45, 72));

        summary.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JButton refresh = new JButton("Perbarui Notifikasi");
        refresh.addActionListener(e -> load());

        // Panel bagian atas
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);

        top.add(title, BorderLayout.NORTH);
        top.add(summary, BorderLayout.CENTER);
        top.add(refresh, BorderLayout.EAST);
        top.add(panelSimulasi, BorderLayout.SOUTH);

        // Tampilan tabel
        table.setRowHeight(29);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );
        table.getTableHeader().setBackground(
                new Color(229, 236, 245)
        );

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel note = new JLabel(
                "Pengingat otomatis: terlambat dan segera jatuh tempo (maksimal 7 hari)."
        );
        note.setForeground(new Color(90, 100, 115));

        add(note, BorderLayout.SOUTH);

        load();
    }

    // Memuat notifikasi menggunakan tanggal simulasi
    public final void load() {
        loadNotifikasi(tanggalSimulasi);
    }

    // Proses mengambil data notifikasi
    private void loadNotifikasi(LocalDate tanggalSimulasi) {

        model.setRowCount(0);

        int overdue = 0;
        int soon = 0;

        String sql
                = "SELECT t.id_tagihan, k.nomor_kamar, p.nama_lengkap, "
                + "DATE_FORMAT(t.bulan_tagihan,'%Y-%m'), "
                + "t.tanggal_jatuh_tempo, "
                + "DATEDIFF(t.tanggal_jatuh_tempo, ?), "
                + "t.jumlah_tagihan "
                + "FROM tagihan t "
                + "JOIN sewa s ON t.id_sewa=s.id_sewa "
                + "JOIN kamar k ON s.id_kamar=k.id_kamar "
                + "JOIN penyewa p ON s.id_penyewa=p.id_penyewa "
                + "WHERE t.status_tagihan='Belum Lunas' "
                + "AND t.tanggal_jatuh_tempo <= "
                + "DATE_ADD(?, INTERVAL 7 DAY) "
                + "ORDER BY t.tanggal_jatuh_tempo";

        try (
                Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

            // Parameter pertama untuk DATEDIFF
            ps.setDate(1, java.sql.Date.valueOf(tanggalSimulasi));

            // Parameter kedua untuk DATE_ADD
            ps.setDate(2, java.sql.Date.valueOf(tanggalSimulasi));

            try (ResultSet r = ps.executeQuery()) {

                while (r.next()) {

                    int days = r.getInt(6);

                    String status = days < 0
                            ? "TERLAMBAT"
                            : (days == 0
                                    ? "JATUH TEMPO HARI INI"
                                    : "SEGERA JATUH TEMPO");

                    if (days < 0) {
                        overdue++;
                    } else {
                        soon++;
                    }

                    model.addRow(new Object[]{
                        r.getInt(1),
                        r.getString(2),
                        r.getString(3),
                        r.getString(4),
                        r.getDate(5),
                        days < 0
                        ? Math.abs(days) + " hari terlambat"
                        : days + " hari lagi",
                        r.getBigDecimal(7),
                        status
                    });
                }
            }

            summary.setText(
                    "Terlambat: " + overdue
                    + " tagihan | Jatuh tempo dalam 7 hari: "
                    + soon + " tagihan"
            );

        } catch (Exception ex) {
            summary.setText(
                    "Gagal memuat notifikasi: " + ex.getMessage()
            );
            ex.printStackTrace();
        }
    }
}
