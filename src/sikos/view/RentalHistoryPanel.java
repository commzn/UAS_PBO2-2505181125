package sikos.view;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sikos.config.DB;

/** Riwayat seluruh transaksi penyewaan, termasuk sewa aktif dan yang telah selesai. */
public class RentalHistoryPanel extends JPanel {
    private final DefaultTableModel model=new DefaultTableModel(
        new String[]{"ID Sewa","Kamar","Penyewa","No. HP","Tanggal Masuk","Tanggal Keluar","Status","Harga/Bulan"},0){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);
    private final JTextField search=new JTextField(18);
    public RentalHistoryPanel(){
        setLayout(new BorderLayout(12,12));setBackground(new Color(244,247,251));
        setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JLabel title=new JLabel("Riwayat Penyewaan");title.setFont(new Font("SansSerif",Font.BOLD,21));title.setForeground(new Color(28,45,72));
        JButton find=new JButton("Cari"),reload=new JButton("Tampilkan Semua");
        JPanel tools=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));tools.setOpaque(false);
        tools.add(new JLabel("Cari kamar / penyewa:"));tools.add(search);tools.add(find);tools.add(reload);
        table.setRowHeight(29);table.setFont(new Font("SansSerif",Font.PLAIN,13));table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));table.getTableHeader().setBackground(new Color(229,236,245));
        JPanel top=new JPanel(new BorderLayout(8,8));top.setOpaque(false);top.add(title,BorderLayout.NORTH);top.add(tools,BorderLayout.SOUTH);
        add(top,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
        find.addActionListener(e->load(search.getText().trim()));reload.addActionListener(e->{search.setText("");load("");});
        search.addActionListener(e->load(search.getText().trim()));load("");
    }
    private void load(String keyword){
        model.setRowCount(0);
        String sql="SELECT s.id_sewa,k.nomor_kamar,p.nama_lengkap,p.no_hp,s.tanggal_masuk,s.tanggal_keluar,s.status_sewa,k.harga_sewa "+
            "FROM sewa s JOIN kamar k ON s.id_kamar=k.id_kamar JOIN penyewa p ON s.id_penyewa=p.id_penyewa "+
            "WHERE (?='' OR k.nomor_kamar LIKE ? OR p.nama_lengkap LIKE ?) ORDER BY s.tanggal_masuk DESC,s.id_sewa DESC";
        try(Connection c=DB.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            String key="%"+keyword+"%";ps.setString(1,keyword);ps.setString(2,key);ps.setString(3,key);
            try(ResultSet r=ps.executeQuery()){while(r.next())model.addRow(new Object[]{r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getDate(5),r.getDate(6),r.getString(7),r.getBigDecimal(8)});}
        }catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Gagal Memuat Riwayat",JOptionPane.ERROR_MESSAGE);}
    }
}
