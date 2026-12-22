package com.example.kondanganku;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import org.json.JSONException;
import org.json.JSONObject;

/** Detail acara aktif: informasi, jumlah tamu, edit, bagikan, hapus. */
public class DetailAcaraActivity extends BaseActivity {

    private int acaraId;
    private TextView tvStatus, tvPasangan, tvTanggalHero, tvInfoAcara, tvLokasi, tvKeterangan;
    private TextView tvChipTamu, tvChipRsvp;
    private View isiDetail;
    private Button btnBuat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_acara);

        tvStatus = findViewById(R.id.tvStatus);
        isiDetail = findViewById(R.id.isiDetail);
        btnBuat = findViewById(R.id.btnBuat);
        tvPasangan = findViewById(R.id.tvPasangan);
        tvTanggalHero = findViewById(R.id.tvTanggalHero);
        tvInfoAcara = findViewById(R.id.tvInfoAcara);
        tvLokasi = findViewById(R.id.tvLokasi);
        tvKeterangan = findViewById(R.id.tvKeterangan);
        tvChipTamu = findViewById(R.id.tvChipTamu);
        tvChipRsvp = findViewById(R.id.tvChipRsvp);
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnBagikan = findViewById(R.id.btnBagikan);
        TextView btnHapus = findViewById(R.id.btnHapus);

        siapkanNav(TAB_ACARA);

        btnBuat.setOnClickListener(v -> startActivity(new Intent(this, FormAcaraActivity.class)));
        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, FormAcaraActivity.class);
            i.putExtra(Extra.ACARA_ID, acaraId);
            startActivity(i);
        });
        btnBagikan.setOnClickListener(v -> startActivity(new Intent(this, BagikanActivity.class)));
        btnHapus.setOnClickListener(v -> konfirmasiHapus());
        tvStatus.setOnClickListener(v -> muat());
    }

    @Override
    protected void onResume() {
        super.onResume();
        muat();
    }

    private void muat() {
        acaraId = acaraAktifId();
        isiDetail.setVisibility(View.GONE);
        btnBuat.setVisibility(View.GONE);
        tvStatus.setVisibility(View.VISIBLE);

        if (acaraId == 0) {
            tvStatus.setText("Belum ada acara aktif. Buat acara dulu.");
            btnBuat.setVisibility(View.VISIBLE);
            return;
        }

        tvStatus.setText("Memuat...");
        ApiClient.with(this).get("api/acara/" + acaraId, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                Acara a;
                try {
                    a = Acara.fromJson(response.getJSONObject("data"));
                } catch (JSONException e) {
                    onError("Data acara tidak terbaca.");
                    return;
                }
                tampilkan(a);
                muatRekap();
            }

            @Override
            public void onError(String message) {
                tvStatus.setText(message + "\n(ketuk di sini untuk mencoba lagi)");
            }
        });
    }

    private void tampilkan(Acara a) {
        tvStatus.setVisibility(View.GONE);
        isiDetail.setVisibility(View.VISIBLE);
        tvPasangan.setText(a.judul);
        tvTanggalHero.setText(Fmt.tanggalTitik(a.tanggal));
        tvInfoAcara.setText(a.jenisAcara + " " + Fmt.jam(a.jam) + " WIB");
        tvLokasi.setText(a.lokasi);
        tvKeterangan.setText(a.keterangan);
        tvKeterangan.setVisibility(a.keterangan.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void muatRekap() {
        ApiClient.with(this).get("api/acara/" + acaraId + "/rekap", new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                JSONObject d = response.optJSONObject("data");
                if (d != null) {
                    int total = d.optInt("total");
                    tvChipTamu.setText(total + " Tamu");
                    tvChipRsvp.setText((total - d.optInt("belum")) + " RSVP");
                }
            }

            @Override
            public void onError(String message) {
                // jumlah tamu tidak wajib tampil, abaikan
            }
        });
    }

    private void konfirmasiHapus() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus acara?")
                .setMessage("Semua tamu dan ucapan di acara ini ikut terhapus.")
                .setPositiveButton("Hapus", (dialog, which) -> hapus())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void hapus() {
        ApiClient.with(this).delete("api/acara/" + acaraId, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                simpanAcaraAktif(0);
                toast("Acara dihapus");
                Intent i = new Intent(DetailAcaraActivity.this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);
                finish();
            }

            @Override
            public void onError(String message) {
                toast(message);
            }
        });
    }
}
