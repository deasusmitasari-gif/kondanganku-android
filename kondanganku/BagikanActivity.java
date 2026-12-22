package com.example.kondanganku;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

/** Bagikan link undangan umum satu acara (tamu mengisi nama sendiri di halaman web). */
public class BagikanActivity extends BaseActivity {

    private TextView tvStatus, tvPasangan, tvTanggalHero, tvLink;
    private View isiBagikan;
    private Acara acara;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bagikan);

        tvStatus = findViewById(R.id.tvStatus);
        isiBagikan = findViewById(R.id.isiBagikan);
        tvPasangan = findViewById(R.id.tvPasangan);
        tvTanggalHero = findViewById(R.id.tvTanggalHero);
        tvLink = findViewById(R.id.tvLink);
        Button btnSalin = findViewById(R.id.btnSalin);
        Button btnWa = findViewById(R.id.btnWa);

        siapkanNav(TAB_ACARA);

        btnSalin.setOnClickListener(v -> {
            if (acara != null && !acara.linkUmum.isEmpty()) {
                salinTeks("Link undangan", acara.linkUmum);
            }
        });
        btnWa.setOnClickListener(v -> bagikanWa());
        tvStatus.setOnClickListener(v -> muat());

        muat();
    }

    private void muat() {
        int acaraId = acaraAktifId();
        if (acaraId == 0) {
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText("Belum ada acara aktif. Buat acara dulu.");
            return;
        }

        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Memuat...");
        ApiClient.with(this).get("api/acara/" + acaraId, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                try {
                    acara = Acara.fromJson(response.getJSONObject("data"));
                } catch (JSONException e) {
                    onError("Data acara tidak terbaca.");
                    return;
                }
                tvStatus.setVisibility(View.GONE);
                isiBagikan.setVisibility(View.VISIBLE);
                tvPasangan.setText(acara.judul);
                tvTanggalHero.setText(Fmt.tanggal(acara.tanggal, false));
                tvLink.setText(acara.linkUmum.isEmpty() ? "Link belum tersedia" : acara.linkUmum);
            }

            @Override
            public void onError(String message) {
                tvStatus.setText(message + "\n(ketuk di sini untuk mencoba lagi)");
            }
        });
    }

    private void bagikanWa() {
        if (acara == null || acara.linkUmum.isEmpty()) {
            toast("Link undangan belum tersedia.");
            return;
        }
        String pesan = "Dengan penuh sukacita, kami mengundang Anda ke acara " + acara.judul + "\n"
                + Fmt.tanggal(acara.tanggal, true) + ", pukul " + Fmt.jam(acara.jam) + " WIB\n"
                + acara.lokasi + "\n\n"
                + "Buka undangan digital dan konfirmasi kehadiran di sini:\n" + acara.linkUmum;

        Intent kirim = new Intent(Intent.ACTION_SEND);
        kirim.setType("text/plain");
        kirim.putExtra(Intent.EXTRA_TEXT, pesan);
        kirim.setPackage("com.whatsapp");
        try {
            startActivity(kirim);
        } catch (ActivityNotFoundException e) {
            // WhatsApp tidak terpasang: tampilkan pilihan aplikasi lain
            kirim.setPackage(null);
            startActivity(Intent.createChooser(kirim, "Bagikan undangan"));
        }
    }
}
