package sikos.model;
import java.time.LocalDate;
public class Sewa {
 private int idSewa,idKamar,idPenyewa; private LocalDate tanggalMasuk,tanggalKeluar; private String statusSewa;
 public Sewa(int idSewa,int idKamar,int idPenyewa,LocalDate tanggalMasuk,LocalDate tanggalKeluar,String statusSewa){this.idSewa=idSewa;this.idKamar=idKamar;this.idPenyewa=idPenyewa;this.tanggalMasuk=tanggalMasuk;this.tanggalKeluar=tanggalKeluar;this.statusSewa=statusSewa;}
 public int getIdSewa(){return idSewa;} public int getIdKamar(){return idKamar;} public int getIdPenyewa(){return idPenyewa;} public LocalDate getTanggalMasuk(){return tanggalMasuk;} public LocalDate getTanggalKeluar(){return tanggalKeluar;} public String getStatusSewa(){return statusSewa;}
}
