package com.example.kondanganku;

import java.util.Calendar;
import java.util.Locale;

/** Pembantu untuk menampilkan tanggal, jam, dan nomor telepon dalam format Indonesia. */
public final class Fmt {

    private static final String[] HARI = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
    private static final String[] BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli",
            "Agustus", "September", "Oktober", "November", "Desember"};

    private Fmt() {
    }

    /** "2026-12-20" -> "Minggu, 20 Desember 2026" (denganHari = true) atau "20 Desember 2026". */
    public static String tanggal(String ymd, boolean denganHari) {
        if (ymd == null || ymd.length() < 10) {
            return ymd == null ? "" : ymd;
        }
        try {
            int y = Integer.parseInt(ymd.substring(0, 4));
            int m = Integer.parseInt(ymd.substring(5, 7));
            int d = Integer.parseInt(ymd.substring(8, 10));
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(y, m - 1, d);
            String teks = d + " " + BULAN[m - 1] + " " + y;
            if (denganHari) {
                return HARI[c.get(Calendar.DAY_OF_WEEK) - 1] + ", " + teks;
            }
            return teks;
        } catch (Exception e) {
            return ymd;
        }
    }

    /** "2026-12-20" -> "20 · 12 · 2026" */
    public static String tanggalTitik(String ymd) {
        if (ymd == null || ymd.length() < 10) {
            return ymd == null ? "" : ymd;
        }
        try {
            int y = Integer.parseInt(ymd.substring(0, 4));
            int m = Integer.parseInt(ymd.substring(5, 7));
            int d = Integer.parseInt(ymd.substring(8, 10));
            return String.format(Locale.US, "%02d · %02d · %d", d, m, y);
        } catch (Exception e) {
            return ymd;
        }
    }

    /** "10:00:00" atau "10:00" -> "10.00" */
    public static String jam(String waktu) {
        if (waktu == null) {
            return "";
        }
        String s = waktu.length() >= 5 ? waktu.substring(0, 5) : waktu;
        return s.replace(':', '.');
    }

    /** "2026-12-02 00:13:46" -> "2 Desember 2026" */
    public static String tanggalDariWaktu(String waktu) {
        if (waktu == null || waktu.length() < 10) {
            return waktu == null ? "" : waktu;
        }
        return tanggal(waktu.substring(0, 10), false);
    }

    /** "6281234567890" -> "+62 812-3456-7890" */
    public static String noWa(String mentah) {
        if (mentah == null || mentah.isEmpty()) {
            return "Belum ada nomor WhatsApp";
        }
        String digit = mentah.replaceAll("\\D", "");
        if (digit.startsWith("62") && digit.length() > 5) {
            String sisa = digit.substring(2);
            StringBuilder sb = new StringBuilder("+62 ");
            sb.append(sisa, 0, Math.min(3, sisa.length()));
            if (sisa.length() > 3) {
                sb.append('-').append(sisa, 3, Math.min(7, sisa.length()));
            }
            if (sisa.length() > 7) {
                sb.append('-').append(sisa.substring(7));
            }
            return sb.toString();
        }
        return "+" + digit;
    }
}
