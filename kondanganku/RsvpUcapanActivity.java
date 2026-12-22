package com.example.kondanganku;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Rekap konfirmasi kehadiran dan daftar ucapan dari tamu. */
public class RsvpUcapanActivity extends BaseActivity {

    private TextView tvStatus, tvHadir, tvTidak, tvMenunggu;
    private UcapanAdapter adapter;
    private final List<Ucapan> data = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rsvp_ucapan);

        tvStatus = findViewById(R.id.tvStatus);
        tvHadir = findViewById(R.id.tvHadir);
        tvTidak = findViewById(R.id.tvTidak);
        tvMenunggu = findViewById(R.id.tvMenunggu);
        RecyclerView rvUcapan = findViewById(R.id.rvUcapan);

        siapkanNav(TAB_BERANDA);

        adapter = new UcapanAdapter(data);
        rvUcapan.setLayoutManager(new LinearLayoutManager(this));
        rvUcapan.setAdapter(adapter);

        tvStatus.setOnClickListener(v -> muat());
    }

    @Override
    protected void onResume() {
        super.onResume();
        muat();
    }

    private void muat() {
        int acaraId = acaraAktifId();
        if (acaraId == 0) {
            tvStatus.setVisibility(View.VISIBLE);
            tvStatus.setText("Belum ada acara aktif.");
            return;
        }

        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("Memuat...");

        ApiClient.with(this).get("api/acara/" + acaraId + "/rekap", new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                JSONObject d = response.optJSONObject("data");
                if (d != null) {
                    tvHadir.setText(String.valueOf(d.optInt("hadir")));
                    tvTidak.setText(String.valueOf(d.optInt("tidak")));
                    tvMenunggu.setText(String.valueOf(d.optInt("belum") + d.optInt("mungkin")));
                }
            }

            @Override
            public void onError(String message) {
                tvStatus.setVisibility(View.VISIBLE);
                tvStatus.setText(message + "\n(ketuk di sini untuk mencoba lagi)");
            }
        });

        ApiClient.with(this).get("api/acara/" + acaraId + "/ucapan", new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                data.clear();
                try {
                    JSONArray arr = response.optJSONArray("data");
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            data.add(Ucapan.fromJson(arr.getJSONObject(i)));
                        }
                    }
                } catch (JSONException e) {
                    onError("Data dari server tidak terbaca.");
                    return;
                }
                adapter.notifyDataSetChanged();
                if (data.isEmpty()) {
                    tvStatus.setVisibility(View.VISIBLE);
                    tvStatus.setText("Belum ada ucapan dari tamu.");
                } else {
                    tvStatus.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String message) {
                tvStatus.setVisibility(View.VISIBLE);
                tvStatus.setText(message + "\n(ketuk di sini untuk mencoba lagi)");
            }
        });
    }
}
