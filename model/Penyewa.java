package sikos.model;
public class Penyewa {
 private int idPenyewa; private String namaLengkap,noHp;
 public Penyewa(int idPenyewa,String namaLengkap,String noHp){this.idPenyewa=idPenyewa;this.namaLengkap=namaLengkap;this.noHp=noHp;}
 public int getIdPenyewa(){return idPenyewa;} public String getNamaLengkap(){return namaLengkap;} public String getNoHp(){return noHp;}
}
