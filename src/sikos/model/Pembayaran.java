package sikos.model;
import java.math.BigDecimal; import java.time.LocalDate;
public class Pembayaran {
 private int idPembayaran,idTagihan; private LocalDate tanggalBayar; private BigDecimal jumlahBayar; private String metodeBayar;
 public Pembayaran(int idPembayaran,int idTagihan,LocalDate tanggalBayar,BigDecimal jumlahBayar,String metodeBayar){this.idPembayaran=idPembayaran;this.idTagihan=idTagihan;this.tanggalBayar=tanggalBayar;this.jumlahBayar=jumlahBayar;this.metodeBayar=metodeBayar;}
 public int getIdPembayaran(){return idPembayaran;} public int getIdTagihan(){return idTagihan;} public LocalDate getTanggalBayar(){return tanggalBayar;} public BigDecimal getJumlahBayar(){return jumlahBayar;} public String getMetodeBayar(){return metodeBayar;}
}
