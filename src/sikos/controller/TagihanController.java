package sikos.controller;

import java.time.LocalDate;
import java.time.YearMonth;

/** Aturan bisnis untuk menentukan jatuh tempo tagihan bulanan. */
public final class TagihanController {
    private TagihanController() {}

    public static LocalDate hitungTanggalJatuhTempo(LocalDate tanggalMasuk, YearMonth periode) {
        int hari = Math.min(tanggalMasuk.getDayOfMonth(), periode.lengthOfMonth());
        return periode.atDay(hari);
    }
}
