package sikos.model;
public class Penyewa {
 private int idPenyewa; private String namaLengkap,noHp,asalInstansi;
 public Penyewa(int idPenyewa,String namaLengkap,String noHp,String asalInstansi){this.idPenyewa=idPenyewa;this.namaLengkap=namaLengkap;this.noHp=noHp;this.asalInstansi=asalInstansi;}
 public int getIdPenyewa(){return idPenyewa;} public String getNamaLengkap(){return namaLengkap;} public String getNoHp(){return noHp;} public String getAsalInstansi(){return asalInstansi;}
}
