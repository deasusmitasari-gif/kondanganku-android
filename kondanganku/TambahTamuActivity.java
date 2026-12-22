package com.example.kondanganku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import org.json.JSONException;
import org.json.JSONObject;

/** Form tambah tamu untuk acara aktif. */
public class TambahTamuActivity extends BaseActivity {

    private EditText etNama, etNoWa;
    private Button btnSimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_tamu);

        etNama = findViewById(R.id.etNama);
        etNoWa = findViewById(R.id.etNoWa);
        btnSimpan = findViewById(R.id.btnSimpan);
        Button btnBatal = findViewById(R.id.btnBatal);

        siapkanNav(TAB_TAMU);

        btnBatal.setOnClickListener(v -> finish());
        btnSimpan.setOnClickListener(v -> simpan());
    }

    private void simpan() {
        int acaraId = acaraAktifId();
        String nama = etNama.getText().toString().trim();
        String noWa = etNoWa.getText().toString().trim();

        if (acaraId == 0) {
            toast("Buat acara dulu di menu Beranda.");
            return;
        }
        if (nama.isEmpty()) {
            toast("Nama tamu wajib diisi.");
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("nama", nama);
            body.put("no_wa", noWa);
        } catch (JSONException e) {
            toast("Gagal menyiapkan data.");
            return;
        }

        btnSimpan.setEnabled(false);
        ApiClient.with(this).post("api/acara/" + acaraId + "/tamu", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject response) {
                toast("Tamu ditambahkan");
                finish();
            }

            @Override
            public void onError(String message) {
                btnSimpan.setEnabled(true);
                toast(message);
            }
        });
    }
}
