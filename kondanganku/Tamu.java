package com.example.kondanganku;

import org.json.JSONObject;

/** Model data satu tamu undangan (cermin tabel "tamu" di server). */
public class Tamu {

    public int id;
    public int acaraId;
    public String nama = "";
    public String noWa = "";
    public String token = "";
    public String statusRsvp = "belum";
    public int jumlahOrang = 1;
    public String linkUndangan = "";

    public static Tamu fromJson(JSONObject o) {
        Tamu t = new Tamu();
        t.id = JsonUtil.num(o, "id");
        t.acaraId = JsonUtil.num(o, "acara_id");
        t.nama = JsonUtil.str(o, "nama");
        t.noWa = JsonUtil.str(o, "no_wa");
        t.token = JsonUtil.str(o, "token");
        t.statusRsvp = JsonUtil.str(o, "status_rsvp");
        t.jumlahOrang = JsonUtil.num(o, "jumlah_orang");
        t.linkUndangan = JsonUtil.str(o, "link_undangan");
        return t;
    }

    public boolean sudahMenjawab() {
        return !"belum".equals(statusRsvp);
    }

    public String statusLabel() {
        switch (statusRsvp) {
            case "hadir":
                return "Hadir";
            case "tidak":
                return "Tidak hadir";
            case "mungkin":
                return "Mungkin";
            default:
                return "Belum RSVP";
        }
    }
}
