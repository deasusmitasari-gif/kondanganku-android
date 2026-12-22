package com.example.kondanganku;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.Locale;

/** Form untuk membuat acara baru, atau mengubah acara kalau ada ACARA_ID. */
public class FormAcaraActivity extends BaseActivity {

    private static final String[] JENIS = {"Resepsi", "Akad Nikah", "Akad & Resepsi", "Lamaran", "Syukuran"};

    private int acaraId = 0; // 0 = acara baru
    private String tanggalIso = ""; // yyyy-MM-dd, dikirim ke server
    private String jamHhmm = "";    // HH:mm, dikirim ke server

    private EditText etWanita, etPria, etTanggal, etJam, etJenis, etLokasi, etKeterangan;
    private Button btnSimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_acara);

        acaraId = getIntent().getIntExtra(Extra.ACARA_ID, 0);

        TextView tvFormJudul = findViewById(R.id.tvFormJudul);
        etWanita = findViewById(R.id.etWanita);
        etPria = findViewById(R.id.etPria);
        etTanggal = findViewById(R.id.etTanggal);
        etJam = findViewById(R.id.etJam);
        etJenis = findViewById(R.id.etJenis);
        etLokasi = findViewById(R.id.etLokasi);
        etKeterangan = findViewById(R.id.etKeterangan);
        btnSimpan = findViewById(R.id.btnSimpan);

        tvFormJudul.setText(acaraId == 0 ? "Buat acara baru" : "Ubah acara");
        etJenis.setText(JENIS[0]);

        etTanggal.setOnClickListener(v -> pilihTanggal());
        etJam.setOnClickListener(v -> pilihJam());
        etJenis.setOnClickListener(v -> pilihJenis());
        btnSimpan.setOnClickListener(v -> simpan());

        if (acaraId != 0) {
            muatData();
        }
    }

    private void pilihTanggal() {
        Calendar c = Calendar.getInstance();
        if (tanggalIso.length() >= 10) {
            try {
                c.set(Integer.parseInt(tanggalIso.substring(0, 4)),
                        Integer.parseInt(tanggalIso.substring(5, 7)) - 1,
                        Integer.parseInt(tanggalIso.substring(8, 10)));
            } catch (NumberFormatException ignored) {
                // pakai tanggal hari ini
            }
        }
        new DatePickerDialog(this, (view, tahun, bulan, hari) -> {
            tanggalIso = String.format(Locale.US, "%04d-%02d-%02d", tahun, bulan + 1, hari);
            etTanggal.setText(Fmt.tanggal(tanggalIso, false));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void pilihJam() {
        int jam = 10;
        int menit = 0;
        if (jamHhmm.length() == 5) {
            try {
                jam = Integer.parseInt(jamHhmm.substring(0, 2));
                menit = Integer.parseInt(jamHhmm.substring(3, 5));
            } catch (NumberFormatException ignored) {
                // pakai jam 10.00
            }
        }
        new TimePickerDialog(this, (view, j, m) -> {
            jamHhmm = String.format(Locale.US, "%02d:%02d", j, m);
            etJam.setText(Fmt.jam(jamHhmm) + " WIB");
        }, jam, menit, true).show();
    }

    private void pilihJenis() {
        new AlertDialog.Builder(this)
                .setTitle("Jenis acara")
                .setItems(JENIS, (dialog, which) -> etJenis.setText(JENIS[which]))
                .show();
    }

    // Mode ubah: ambil data acara dari server lalu isi ke formulir
    private void muatData() {
        ApiClient.with(this).get("api/acara/" + acaraId, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                try {
                    Acara a = Acara.fromJson(response.getJSONObject("data"));
                    etWanita.setText(a.mempelaiWanita);
                    etPria.setText(a.mempelaiPria);
                    tanggalIso = a.tanggal;
                    etTanggal.setText(Fmt.tanggal(a.tanggal, false));
                    jamHhmm = a.jam;
                    etJam.setText(Fmt.jam(a.jam) + " WIB");
                    etJenis.setText(a.jenisAcara);
                    etLokasi.setText(a.lokasi);
                    etKeterangan.setText(a.keterangan);
                } catch (JSONException e) {
                    onError("Data acara tidak terbaca.");
                }
            }

            @Override
            public void onError(String message) {
                toast(message);
            }
        });
    }

    private void simpan() {
        String wanita = etWanita.getText().toString().trim();
        String pria = etPria.getText().toString().trim();
        String jenis = etJenis.getText().toString().trim();
        String lokasi = etLokasi.getText().toString().trim();
        String keterangan = etKeterangan.getText().toString().trim();

        if (wanita.isEmpty() || pria.isEmpty() || tanggalIso.isEmpty() || jamHhmm.isEmpty()
                || jenis.isEmpty() || lokasi.isEmpty()) {
            toast("Nama mempelai, tanggal, waktu, jenis acara, dan lokasi wajib diisi.");
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("mempelai_wanita", wanita);
            body.put("mempelai_pria", pria);
            body.put("jenis_acara", jenis);
            body.put("tanggal", tanggalIso);
            body.put("jam", jamHhmm);
            body.put("lokasi", lokasi);
            body.put("keterangan", keterangan);
        } catch (JSONException e) {
            toast("Gagal menyiapkan data.");
            return;
        }

        btnSimpan.setEnabled(false); // cegah tekan dua kali

        ApiClient.Callback hasil = new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                if (acaraId == 0) {
                    // Acara yang baru dibuat langsung menjadi acara aktif
                    JSONObject data = response.optJSONObject("data");
                    if (data != null && data.optInt("id") > 0) {
                        simpanAcaraAktif(data.optInt("id"));
                    }
                    Intent i = new Intent(FormAcaraActivity.this, DetailAcaraActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(i);
                }
                toast(response.optString("message", "Tersimpan"));
                finish();
            }

            @Override
            public void onError(String message) {
                btnSimpan.setEnabled(true);
                toast(message);
            }
        };

        if (acaraId == 0) {
            ApiClient.with(this).post("api/acara", body, hasil);
        } else {
            ApiClient.with(this).put("api/acara/" + acaraId, body, hasil);
        }
    }
}
