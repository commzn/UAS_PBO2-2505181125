package sikos.controller;

/** Validasi aturan pembayaran SIKOS. */
public final class PembayaranController {
    private PembayaranController() {}

    public static String validasiMetode(String metode) {
        if (metode == null) throw new IllegalArgumentException("Metode pembayaran wajib diisi.");
        String nilai = metode.trim();
        if (!nilai.equalsIgnoreCase("Cash") && !nilai.equalsIgnoreCase("Transfer")) {
            throw new IllegalArgumentException("Metode hanya Cash atau Transfer.");
        }
        return nilai.substring(0, 1).toUpperCase() + nilai.substring(1).toLowerCase();
    }
}
