package com.example.kondanganku;

/**
 * Pengaturan aplikasi. Ubah BASE_URL sesuai cara Anda menjalankan server.
 * BASE_URL wajib diakhiri tanda garis miring (/).
 */
public final class ApiConfig {

    private ApiConfig() {
    }

    // HP asli lewat kabel USB (adb reverse)     : http://localhost:8080/
    // Emulator Android                          : http://10.0.2.2:8080/
    // HP asli (satu WiFi dengan laptop)         : http://192.168.x.x:8080/  (IP laptop Anda)
    // Server online (hosting / tunnel)          : https://domainanda.com/
    public static final String BASE_URL = "https://loc-voting-greetings-barbara.trycloudflare.com/";

    // Nama yang tampil di sapaan "Halo, ...!" pada Beranda (belum ada fitur login)
    public static final String NAMA_PENGGUNA = "Dea";
}