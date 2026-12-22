package com.example.kondanganku;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Beranda: ringkasan acara aktif, jumlah tamu, dan progres konfirmasi. */
public class MainActivity extends BaseActivity {

    private TextView tvStatus, tvNamaAcara, tvWaktuAcara, tvChipStatus;
    private TextView tvTotal, tvSudahRsvp, tvPersen, tvBelum;
    private ProgressBar progressRsvp;
    private Acara aktif;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvSapaan = findViewById(R.id.tvSapaan);
        tvStatus = findViewById(R.id.tvStatus);
        tvNamaAcara = findViewById(R.id.tvNamaAcara);
        tvWaktuAcara = findViewById(R.id.tvWaktuAcara);
        tvChipStatus = findViewById(R.id.tvChipStatus);
        tvTotal = findViewById(R.id.tvTotal);
        tvSudahRsvp = findViewById(R.id.tvSudahRsvp);
        tvPersen = findViewById(R.id.tvPersen);
        tvBelum = findViewById(R.id.tvBelum);
        progressRsvp = findViewById(R.id.progressRsvp);
        Button btnBuat = findViewById(R.id.btnBuat);

        tvSapaan.setText("Halo, " + ApiConfig.NAMA_PENGGUNA + "!");
        siapkanNav(TAB_BERANDA);

        btnBuat.setOnClickListener(v -> startActivity(new Intent(this, FormAcaraActivity.class)));
        tvStatus.setOnClickListener(v -> muat()); // ketuk pesan kesalahan untuk mencoba lagi
        findViewById(R.id.cardAktif).setOnClickListener(v -> {
            if (aktif != null) {
                bukaTab(DetailAcaraActivity.class);
            }
        });
        View.OnClickListener keRsvp = v -> {
            if (aktif != null) {
                startActivity(new Intent(this, RsvpUcapanActivity.class));
            }
        };
        findViewById(R.id.cardTotal).setOnClickListener(keRsvp);
        findViewById(R.id.cardRsvp).setOnClickListener(keRsvp);
        findViewById(R.id.cardProgress).setOnClickListener(keRsvp);
    }

    // Dipanggil setiap halaman tampil lagi, jadi data selalu segar setelah tambah/ubah/hapus
    @Override
    protected void onResume() {
        super.onResume();
        muat();
    }

    private void muat() {
        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Memuat...");

        ApiClient.with(this).get("api/acara", new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                List<Acara> daftar = new ArrayList<>();
                try {
                    JSONArray arr = response.optJSONArray("data");
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            daftar.add(Acara.fromJson(arr.getJSONObject(i)));
                        }
                    }
                } catch (JSONException e) {
                    onError("Data dari server tidak terbaca.");
                    return;
                }

                // Acara aktif = yang tersimpan; kalau tidak ada, pakai yang paling baru
                aktif = null;
                int tersimpan = acaraAktifId();
                for (Acara a : daftar) {
                    if (a.id == tersimpan) {
                        aktif = a;
                    }
                }
                if (aktif == null && !daftar.isEmpty()) {
                    aktif = daftar.get(0);
                }
                simpanAcaraAktif(aktif == null ? 0 : aktif.id);

                tampilkan();
                if (aktif != null) {
                    muatRekap();
                }
            }

            @Override
            public void onError(String message) {
                tvStatus.setText(message + "\n(ketuk di sini untuk mencoba lagi)");
            }
        });
    }

    private void tampilkan() {
        tvStatus.setVisibility(View.GONE);
        if (aktif == null) {
            tvNamaAcara.setText("Belum ada acara");
            tvWaktuAcara.setText("Ketuk tombol di bawah untuk membuat acara.");
            tvChipStatus.setVisibility(View.GONE);
            isiRekap(0, 0);
            return;
        }
        tvNamaAcara.setText(aktif.judul);
        tvWaktuAcara.setText(Fmt.tanggal(aktif.tanggal, true) + " · " + Fmt.jam(aktif.jam) + " WIB");
        tvChipStatus.setVisibility(View.VISIBLE);
    }

    private void muatRekap() {
        ApiClient.with(this).get("api/acara/" + aktif.id + "/rekap", new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                JSONObject d = response.optJSONObject("data");
                if (d != null) {
                    isiRekap(d.optInt("total"), d.optInt("belum"));
                }
            }

            @Override
            public void onError(String message) {
                tvStatus.setVisibility(View.VISIBLE);
                tvStatus.setText(message + "\n(ketuk di sini untuk mencoba lagi)");
            }
        });
    }

    private void isiRekap(int total, int belum) {
        int sudah = total - belum;
        int persen = total == 0 ? 0 : Math.round(sudah * 100f / total);
        tvTotal.setText(String.valueOf(total));
        tvSudahRsvp.setText(String.valueOf(sudah));
        tvPersen.setText(persen + "% tamu sudah merespons");
        progressRsvp.setProgress(persen);
        tvBelum.setText(belum + " tamu belum konfirmasi");
    }
}
