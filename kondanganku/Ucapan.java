package com.example.kondanganku;

import org.json.JSONObject;

/** Model satu ucapan dari tamu. */
public class Ucapan {

    public int id;
    public String nama = "";
    public String isi = "";
    public String waktu = "";

    public static Ucapan fromJson(JSONObject o) {
        Ucapan u = new Ucapan();
        u.id = JsonUtil.num(o, "id");
        u.nama = JsonUtil.str(o, "nama");
        u.isi = JsonUtil.str(o, "isi");
        u.waktu = JsonUtil.str(o, "waktu");
        return u;
    }
}
