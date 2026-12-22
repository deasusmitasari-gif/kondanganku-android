package com.example.kondanganku;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Profil sederhana + daftar acara untuk berganti acara aktif. */
public class ProfilActivity extends BaseActivity {

    private TextView tvStatus;
    private AcaraAdapter adapter;
    private final List<Acara> data = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        TextView tvNama = findViewById(R.id.tvNama);
        tvStatus = findViewById(R.id.tvStatus);
        RecyclerView rvAcara = findViewById(R.id.rvAcara);
        Button btnBuat = findViewById(R.id.btnBuat);

        tvNama.setText(ApiConfig.NAMA_PENGGUNA);
        siapkanNav(TAB_PROFIL);

        adapter = new AcaraAdapter(data, acara -> {
            simpanAcaraAktif(acara.id);
            adapter.setAktifId(acara.id);
            adapter.notifyDataSetChanged();
            toast("Acara aktif: " + acara.judul);
        });
        rvAcara.setLayoutManager(new LinearLayoutManager(this));
        rvAcara.setAdapter(adapter);

        btnBuat.setOnClickListener(v -> startActivity(new Intent(this, FormAcaraActivity.class)));
        tvStatus.setOnClickListener(v -> muat());
    }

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
                data.clear();
                try {
                    JSONArray arr = response.optJSONArray("data");
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            data.add(Acara.fromJson(arr.getJSONObject(i)));
                        }
                    }
                } catch (JSONException e) {
                    onError("Data dari server tidak terbaca.");
                    return;
                }
                adapter.setAktifId(acaraAktifId());
                adapter.notifyDataSetChanged();
                if (data.isEmpty()) {
                    tvStatus.setText("Belum ada acara.");
                } else {
                    tvStatus.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String message) {
                tvStatus.setText(message + "\n(ketuk di sini untuk mencoba lagi)");
            }
        });
    }
}
