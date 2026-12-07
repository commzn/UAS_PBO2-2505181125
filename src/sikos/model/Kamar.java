package sikos.model;
import java.math.BigDecimal;
public class Kamar {
 private int idKamar; private String nomorKamar, tipeKamar, fasilitas; private BigDecimal hargaSewa;
 public Kamar(int idKamar,String nomorKamar,String tipeKamar,BigDecimal hargaSewa,String fasilitas){this.idKamar=idKamar;this.nomorKamar=nomorKamar;this.tipeKamar=tipeKamar;this.hargaSewa=hargaSewa;this.fasilitas=fasilitas;}
 public int getIdKamar(){return idKamar;} public String getNomorKamar(){return nomorKamar;} public String getTipeKamar(){return tipeKamar;} public BigDecimal getHargaSewa(){return hargaSewa;} public String getFasilitas(){return fasilitas;}
}
