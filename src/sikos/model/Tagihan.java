package sikos.model;
import java.math.BigDecimal; import java.time.LocalDate;
public class Tagihan {
 private int idTagihan,idSewa; private LocalDate bulanTagihan,tanggalJatuhTempo; private BigDecimal jumlahTagihan; private String statusTagihan;
 public Tagihan(int idTagihan,int idSewa,LocalDate bulanTagihan,BigDecimal jumlahTagihan,LocalDate tanggalJatuhTempo,String statusTagihan){this.idTagihan=idTagihan;this.idSewa=idSewa;this.bulanTagihan=bulanTagihan;this.jumlahTagihan=jumlahTagihan;this.tanggalJatuhTempo=tanggalJatuhTempo;this.statusTagihan=statusTagihan;}
 public int getIdTagihan(){return idTagihan;} public int getIdSewa(){return idSewa;} public LocalDate getBulanTagihan(){return bulanTagihan;} public BigDecimal getJumlahTagihan(){return jumlahTagihan;} public LocalDate getTanggalJatuhTempo(){return tanggalJatuhTempo;} public String getStatusTagihan(){return statusTagihan;}
}
