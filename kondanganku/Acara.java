package com.example.kondanganku;

import org.json.JSONObject;

/** Model data satu acara (cermin tabel "acara" di server). */
public class Acara {

    public int id;
    public String judul = "";
    public String mempelaiWanita = "";
    public String mempelaiPria = "";
    public String jenisAcara = "";
    public String kode = "";
    public String tanggal = "";
    public String jam = "";
    public String lokasi = "";
    public String keterangan = "";
    public String linkUmum = "";
    public int jumlahTamu;
    public int jumlahHadir;

    public static Acara fromJson(JSONObject o) {
        Acara a = new Acara();
        a.id = JsonUtil.num(o, "id");
        a.judul = JsonUtil.str(o, "judul");
        a.mempelaiWanita = JsonUtil.str(o, "mempelai_wanita");
        a.mempelaiPria = JsonUtil.str(o, "mempelai_pria");
        a.jenisAcara = JsonUtil.str(o, "jenis_acara");
        a.kode = JsonUtil.str(o, "kode");
        a.tanggal = JsonUtil.str(o, "tanggal");
        String jamPenuh = JsonUtil.str(o, "jam");
        a.jam = jamPenuh.length() >= 5 ? jamPenuh.substring(0, 5) : jamPenuh; // 10:00:00 -> 10:00
        a.lokasi = JsonUtil.str(o, "lokasi");
        a.keterangan = JsonUtil.str(o, "keterangan");
        a.linkUmum = JsonUtil.str(o, "link_umum");
        a.jumlahTamu = JsonUtil.num(o, "jumlah_tamu");
        a.jumlahHadir = JsonUtil.num(o, "jumlah_hadir");
        return a;
    }
}
