package sikos.view;

import java.awt.*;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sikos.config.DB;
import sikos.controller.PembayaranController;
import java.sql.*;

public class PaymentPanel extends JPanel {

    private static final Color BG = new Color(244, 247, 251);
    private static final Color NAVY = new Color(28, 45, 72);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public JPanel paymentPanel() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel heading = new JLabel("Pembayaran");
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(NAVY);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID Tagihan", "ID Sewa", "Bulan", "Jumlah", "Jatuh Tempo", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 8));
        fields.setOpaque(false);
        JTextField id = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField amount = new JTextField();
        JTextField method = new JTextField("Cash");
        addField(fields, "ID Tagihan", id);
        addField(fields, "Tanggal bayar (YYYY-MM-DD)", date);
        addField(fields, "Jumlah bayar (harus lunas)", amount);
        addField(fields, "Metode (Cash/Transfer)", method);

        JButton pay = button("Simpan Pembayaran", new Color(34, 139, 100));
        JButton receipt = button("Cetak Bukti Pembayaran", NAVY);
        JButton reload = button("Muat Ulang", new Color(90, 105, 125));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        actions.setOpaque(false);
        actions.add(pay);
        actions.add(receipt);
        actions.add(reload);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);
        bottom.add(fields, BorderLayout.CENTER);
        bottom.add(actions, BorderLayout.SOUTH);

        p.add(heading, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);

        Runnable load = () -> {
            model.setRowCount(0);
            String sql = "SELECT id_tagihan,id_sewa,DATE_FORMAT(bulan_tagihan,'%Y-%m'),"
                    + "jumlah_tagihan,tanggal_jatuh_tempo,status_tagihan "
                    + "FROM tagihan ORDER BY id_tagihan DESC";
            try (Connection c = DB.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getInt(1), rs.getInt(2), rs.getString(3),
                        rs.getBigDecimal(4), rs.getDate(5), rs.getString(6)});
                }
            } catch (Exception ex) {
                error(ex);
            }
        };

        pay.addActionListener(e -> {
            try {
                int tagihanId = Integer.parseInt(id.getText().trim());
                LocalDate paidDate = LocalDate.parse(date.getText().trim());
                BigDecimal paidAmount = new BigDecimal(amount.getText().trim());
                if (paidAmount.signum() <= 0) {
                    throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0.");
                }
                String paymentMethod = PembayaranController.validasiMetode(method.getText());
                DB.resetAutoIncrement("pembayaran");

                try (Connection c = DB.getConnection()) {
                    c.setAutoCommit(false);
                    try {
                        try (PreparedStatement q = c.prepareStatement(
                                "SELECT jumlah_tagihan,status_tagihan FROM tagihan WHERE id_tagihan=? FOR UPDATE")) {
                            q.setInt(1, tagihanId);
                            try (ResultSet rs = q.executeQuery()) {
                                if (!rs.next()) {
                                    throw new SQLException("Tagihan tidak ditemukan.");
                                }
                                if ("Lunas".equals(rs.getString("status_tagihan"))) {
                                    throw new SQLException("Tagihan sudah lunas.");
                                }
                                if (paidAmount.compareTo(rs.getBigDecimal("jumlah_tagihan")) != 0) {
                                    throw new SQLException("Jumlah pembayaran harus sama dengan jumlah tagihan.");
                                }
                            }
                        }
                        try (PreparedStatement ps = c.prepareStatement(
                                "INSERT INTO pembayaran(id_tagihan,tanggal_bayar,jumlah_bayar,metode_bayar) VALUES(?,?,?,?)")) {
                            ps.setInt(1, tagihanId);
                            ps.setDate(2, Date.valueOf(paidDate));
                            ps.setBigDecimal(3, paidAmount);
                            ps.setString(4, paymentMethod);
                            ps.executeUpdate();
                        }
                        try (PreparedStatement u = c.prepareStatement(
                                "UPDATE tagihan SET status_tagihan='Lunas' WHERE id_tagihan=?")) {
                            u.setInt(1, tagihanId);
                            u.executeUpdate();
                        }
                        c.commit();
                    } catch (Exception ex) {
                        c.rollback();
                        throw ex;
                    }
                }
                load.run();
                JOptionPane.showMessageDialog(this,
                        "Pembayaran berhasil disimpan. Pilih tagihan berstatus Lunas untuk mencetak bukti.",
                        "Pembayaran Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                error(ex);
            }
        });

        receipt.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected < 0) {
                warn("Pilih tagihan yang sudah lunas pada tabel terlebih dahulu.");
                return;
            }
            int modelRow = table.convertRowIndexToModel(selected);
            String status = String.valueOf(model.getValueAt(modelRow, 5));
            if (!"Lunas".equalsIgnoreCase(status)) {
                warn("Bukti pembayaran hanya tersedia untuk tagihan yang sudah lunas.");
                return;
            }
            int tagihanId = ((Number) model.getValueAt(modelRow, 0)).intValue();
            showReceipt(tagihanId);
        });

        reload.addActionListener(e -> load.run());
        load.run();
        return p;
    }

    private void showReceipt(int tagihanId) {
        String sql = "SELECT p.id_pembayaran,t.id_tagihan,s.id_sewa,k.nomor_kamar,"
                + "py.nama_lengkap,py.no_hp,t.bulan_tagihan,p.tanggal_bayar,p.jumlah_bayar,"
                + "p.metode_bayar,t.tanggal_jatuh_tempo "
                + "FROM pembayaran p JOIN tagihan t ON p.id_tagihan=t.id_tagihan "
                + "JOIN sewa s ON t.id_sewa=s.id_sewa "
                + "JOIN kamar k ON s.id_kamar=k.id_kamar "
                + "JOIN penyewa py ON s.id_penyewa=py.id_penyewa "
                + "WHERE t.id_tagihan=? AND t.status_tagihan='Lunas'";

        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tagihanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Data pembayaran tidak ditemukan untuk tagihan ini.");
                }

                String paidDate = rs.getDate("tanggal_bayar").toLocalDate().format(DATE_FORMAT);
                String dueDate = rs.getDate("tanggal_jatuh_tempo").toLocalDate().format(DATE_FORMAT);
                String period = rs.getDate("bulan_tagihan").toLocalDate().format(DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("id", "ID")));
                String amount = RUPIAH.format(rs.getBigDecimal("jumlah_bayar"));

                String html = "<html><body style='font-family:Arial,sans-serif;color:#263449;background:#ffffff;'>"
                        + "<div style='width:520px;margin:10px auto;border:1px solid #d9e1eb;padding:24px;'>"
                        + "<div style='text-align:center;background:#1c2d48;color:white;padding:18px;'>"
                        + "<h1 style='margin:0;font-size:23px;'>SIKOS</h1>"
                        + "<div style='font-size:12px;letter-spacing:2px;'>SISTEM INFORMASI KOS</div></div>"
                        + "<h2 style='text-align:center;color:#1c2d48;margin-bottom:4px;'>BUKTI PEMBAYARAN</h2>"
                        + "<p style='text-align:center;color:#718096;font-size:12px;margin-top:0;'>Pembayaran sewa kamar</p>"
                        + "<hr style='border:0;border-top:1px solid #d9e1eb;'>"
                        + "<table style='width:100%;font-size:13px;border-collapse:collapse;'>"
                        + receiptRow("No. Pembayaran", String.valueOf(rs.getInt("id_pembayaran")))
                        + receiptRow("No. Tagihan", String.valueOf(rs.getInt("id_tagihan")))
                        + receiptRow("ID Penyewaan", String.valueOf(rs.getInt("id_sewa")))
                        + receiptRow("Nama Penyewa", htmlEscape(rs.getString("nama_lengkap")))
                        + receiptRow("No. HP", htmlEscape(rs.getString("no_hp")))
                        + receiptRow("Nomor Kamar", htmlEscape(rs.getString("nomor_kamar")))
                        + receiptRow("Periode Tagihan", htmlEscape(period))
                        + receiptRow("Jatuh Tempo", dueDate)
                        + receiptRow("Tanggal Bayar", paidDate)
                        + receiptRow("Metode Bayar", htmlEscape(rs.getString("metode_bayar")))
                        + "</table><div style='margin-top:18px;background:#f0f7f4;padding:16px;text-align:center;'>"
                        + "<div style='font-size:12px;color:#557365;'>TOTAL DIBAYAR</div>"
                        + "<div style='font-size:23px;font-weight:bold;color:#21845e;'>" + htmlEscape(amount) + "</div>"
                        + "<div style='font-weight:bold;color:#21845e;margin-top:5px;'>LUNAS</div></div>"
                        + "<p style='text-align:center;font-size:12px;color:#718096;margin-top:24px;'>"
                        + "Terima kasih telah melakukan pembayaran.<br>Harap simpan bukti pembayaran ini.</p>"
                        + "</div></body></html>";

                JEditorPane preview = new JEditorPane("text/html", html);
                preview.setEditable(false);
                preview.setBackground(Color.WHITE);
                preview.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
                JScrollPane scroll = new JScrollPane(preview);
                scroll.setPreferredSize(new Dimension(590, 620));

                int choice = JOptionPane.showConfirmDialog(this, scroll,
                        "Pratinjau Bukti Pembayaran", JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);
                if (choice == JOptionPane.OK_OPTION) {
                    try {
                        preview.print(null, null, true, null, null, true);
                    } catch (PrinterException ex) {
                        error(ex);
                    }
                }
            }
        } catch (Exception ex) {
            error(ex);
        }
    }

    private String receiptRow(String label, String value) {
        return "<tr><td style='padding:7px 4px;color:#718096;width:42%;'>" + label
                + "</td><td style='padding:7px 4px;text-align:right;font-weight:bold;'>"
                + value + "</td></tr>";
    }

    private String htmlEscape(String value) {
        if (value == null) {
            return "-";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        return b;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(229, 236, 245));
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.WARNING_MESSAGE);
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
