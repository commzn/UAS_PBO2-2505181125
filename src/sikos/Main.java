package sikos;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.ChangeListener;
import sikos.view.*;

public class Main extends JFrame {
    private final Color NAVY = new Color(31, 48, 74);
    private final Color BG = new Color(245, 247, 250);

    public Main() {
        setTitle("SIKOS - Sistem Informasi Manajemen Kos-Kosan");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel("SIKOS  |  Sistem Informasi Manajemen Kos-Kosan");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        DashboardPanel dashboard = new DashboardPanel();
        JButton refresh = new JButton("Refresh Dashboard");
        refresh.addActionListener(e -> dashboard.refresh());
        header.add(title, BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBackground(Color.WHITE);
        tabs.addTab("Dashboard", dashboard);
        tabs.addTab("Data Kamar", new MasterDataPanel().crudPanel("kamar"));
        tabs.addTab("Data Penyewa", new MasterDataPanel().crudPanel("penyewa"));
        tabs.addTab("Penyewaan", new RentalPanel().rentalPanel());
        tabs.addTab("Tagihan", new BillingPanel().billingPanel());
        tabs.addTab("Pembayaran", new PaymentPanel().paymentPanel());
        tabs.addTab("Laporan", new ReportPanel().reportPanel());
        tabs.addTab("Riwayat Sewa", new RentalHistoryPanel());
        tabs.addTab("Notifikasi", new NotificationPanel());

        // Perbarui statistik setiap kali pengguna kembali ke tab Dashboard.
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 0) {
                dashboard.refresh();
            }
        });

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    public static void main(String[] args) {
        UIManager.put("Panel.background", new Color(244,247,251));
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("Button.font", new Font("SansSerif", Font.BOLD, 12));
        UIManager.put("Label.font", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("Table.rowHeight", 28);
        UIManager.put("Table.font", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("TableHeader.font", new Font("SansSerif", Font.BOLD, 13));
        UIManager.put("TableHeader.background", new Color(229,236,245));
        UIManager.put("Table.selectionBackground", new Color(214,229,247));
        UIManager.put("TextField.font", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("TabbedPane.font", new Font("SansSerif", Font.BOLD, 13));
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
