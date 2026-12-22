package com.example.kondanganku;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Daftar tamu acara aktif: cari, filter, tambah, hapus, dan bagikan link undangan. */
public class TamuActivity extends BaseActivity {

    private static final String FILTER_SEMUA = "semua";
    private static final String FILTER_HADIR = "hadir";
    private static final String FILTER_BELUM = "belum";

    private int acaraId;
    private Acara acara; // untuk isi pesan undangan, bisa null kalau belum termuat

    private TextView tvStatus, tvFilterSemua, tvFilterHadir, tvFilterBelum;
    private EditText etCari;
    private TamuAdapter adapter;
    private final List<Tamu> semua = new ArrayList<>();
    private final List<Tamu> tampil = new ArrayList<>();
    private String filter = FILTER_SEMUA;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tamu);

        tvStatus = findViewById(R.id.tvStatus);
        tvFilterSemua = findViewById(R.id.tvFilterSemua);
        tvFilterHadir = findViewById(R.id.tvFilterHadir);
        tvFilterBelum = findViewById(R.id.tvFilterBelum);
        etCari = findViewById(R.id.etCari);
        Button btnTambah = findViewById(R.id.btnTambah);
        RecyclerView rvTamu = findViewById(R.id.rvTamu);

        siapkanNav(TAB_TAMU);

        adapter = new TamuAdapter(tampil, tamu -> dialogPilihan(tamu));
        rvTamu.setLayoutManager(new LinearLayoutManager(this));
        rvTamu.setAdapter(adapter);

        tvFilterSemua.setOnClickListener(v -> setFilter(FILTER_SEMUA));
        tvFilterHadir.setOnClickListener(v -> setFilter(FILTER_HADIR));
        tvFilterBelum.setOnClickListener(v -> setFilter(FILTER_BELUM));
        etCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                terapkanFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnTambah.setOnClickListener(v -> {
            if (acaraAktifId() == 0) {
                toast("Buat acara dulu di menu Beranda.");
            } else {
                startActivity(new Intent(this, TambahTamuActivity.class));
            }
        });
        tvStatus.setOnClickListener(v -> muat());

        gayaFilter();
    }

    @Override
    protected void onResume() {
        super.onResume();
        muat();
    }

    private void setFilter(String baru) {
        filter = baru;
        gayaFilter();
        terapkanFilter();
    }

    // Filter yang dipilih diberi garis tepi
    private void gayaFilter() {
        tvFilterSemua.setBackgroundResource(FILTER_SEMUA.equals(filter) ? R.drawable.bg_chip_on : R.drawable.bg_chip);
        tvFilterHadir.setBackgroundResource(FILTER_HADIR.equals(filter) ? R.drawable.bg_chip_on : R.drawable.bg_chip);
        tvFilterBelum.setBackgroundResource(FILTER_BELUM.equals(filter) ? R.drawable.bg_chip_pink_on : R.drawable.bg_chip_pink);
    }

    private void terapkanFilter() {
        String kata = etCari.getText().toString().trim().toLowerCase(Locale.ROOT);
        tampil.clear();
        for (Tamu t : semua) {
            boolean cocokStatus = FILTER_SEMUA.equals(filter)
                    || (FILTER_HADIR.equals(filter) && "hadir".equals(t.statusRsvp))
                    || (FILTER_BELUM.equals(filter) && "belum".equals(t.statusRsvp));
            boolean cocokNama = kata.isEmpty() || t.nama.toLowerCase(Locale.ROOT).contains(kata);
            if (cocokStatus && cocokNama) {
                tampil.add(t);
            }
        }
        adapter.notifyDataSetChanged();

        if (tampil.isEmpty()) {
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText(semua.isEmpty() ? "Belum ada tamu. Ketuk tombol Tambah tamu." : "Tidak ada tamu yang cocok.");
        } else {
            tvStatus.setVisibility(View.GONE);
        }
    }

    private void muat() {
        acaraId = acaraAktifId();
        if (acaraId == 0) {
            semua.clear();
            terapkanFilter();
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText("Belum ada acara aktif. Buat acara dulu di menu Beranda.");
            return;
        }

        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Memuat...");

        // Data acara dipakai untuk isi pesan undangan
        ApiClient.with(this).get("api/acara/" + acaraId, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                try {
                    acara = Acara.fromJson(response.getJSONObject("data"));
                } catch (JSONException e) {
                    acara = null;
                }
            }

            @Override
            public void onError(String message) {
                acara = null;
            }
        });

        ApiClient.with(this).get("api/acara/" + acaraId + "/tamu", new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                semua.clear();
                try {
                    JSONArray arr = response.optJSONArray("data");
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            semua.add(Tamu.fromJson(arr.getJSONObject(i)));
                        }
                    }
                } catch (JSONException e) {
                    onError("Data dari server tidak terbaca.");
                    return;
                }
                terapkanFilter();
            }

            @Override
            public void onError(String message) {
                tvStatus.setVisibility(View.VISIBLE);
                tvStatus.setText(message + "\n(ketuk di sini untuk mencoba lagi)");
            }
        });
    }

    private void dialogPilihan(final Tamu tamu) {
        String[] pilihan = {"Bagikan lewat WhatsApp", "Salin link undangan", "Hapus tamu"};
        new AlertDialog.Builder(this)
                .setTitle(tamu.nama)
                .setItems(pilihan, (dialog, which) -> {
                    if (which == 0) {
                        bagikan(tamu);
                    } else if (which == 1) {
                        salinTeks("Link undangan", tamu.linkUndangan);
                    } else {
                        konfirmasiHapus(tamu);
                    }
                })
                .show();
    }

    private void konfirmasiHapus(final Tamu tamu) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus tamu?")
                .setMessage(tamu.nama + " akan dihapus dari daftar undangan.")
                .setPositiveButton("Hapus", (dialog, which) -> hapus(tamu))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void hapus(Tamu tamu) {
        ApiClient.with(this).delete("api/tamu/" + tamu.id, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                muat();
            }

            @Override
            public void onError(String message) {
                toast(message);
            }
        });
    }

    // Kirim link undangan. Kalau tamu punya nomor WA, langsung buka chat WhatsApp tamu itu.
    private void bagikan(Tamu t) {
        StringBuilder pesan = new StringBuilder();
        pesan.append("Kepada Yth. ").append(t.nama).append(",\n\n");
        pesan.append("Dengan penuh sukacita, kami mengundang Anda");
        if (acara != null) {
            pesan.append(" ke acara ").append(acara.judul).append("\n")
                    .append(Fmt.tanggal(acara.tanggal, true)).append(", pukul ").append(Fmt.jam(acara.jam)).append(" WIB\n")
                    .append(acara.lokasi);
        }
        pesan.append("\n\nBuka undangan digital dan konfirmasi kehadiran di sini:\n").append(t.linkUndangan);

        try {
            if (!t.noWa.isEmpty()) {
                Uri uri = Uri.parse("https://wa.me/" + t.noWa + "?text=" + Uri.encode(pesan.toString()));
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } else {
                Intent kirim = new Intent(Intent.ACTION_SEND);
                kirim.setType("text/plain");
                kirim.putExtra(Intent.EXTRA_TEXT, pesan.toString());
                startActivity(Intent.createChooser(kirim, "Bagikan undangan"));
            }
        } catch (ActivityNotFoundException e) {
            toast("Tidak ada aplikasi untuk membagikan undangan.");
        }
    }
}
