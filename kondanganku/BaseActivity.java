package com.example.kondanganku;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Induk semua halaman: menu bawah (Beranda, Acara, Tamu, Profil) dan penyimpanan
 * "acara aktif" di SharedPreferences, jadi semua halaman tahu acara mana yang sedang dikelola.
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected static final int TAB_BERANDA = 1;
    protected static final int TAB_ACARA = 2;
    protected static final int TAB_TAMU = 3;
    protected static final int TAB_PROFIL = 4;

    private static final String PREF = "kondanganku";
    private static final String KEY_AKTIF = "acara_aktif";

    protected int acaraAktifId() {
        return getSharedPreferences(PREF, MODE_PRIVATE).getInt(KEY_AKTIF, 0);
    }

    protected void simpanAcaraAktif(int id) {
        getSharedPreferences(PREF, MODE_PRIVATE).edit().putInt(KEY_AKTIF, id).apply();
    }

    protected void toast(String pesan) {
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show();
    }

    protected void salinTeks(String label, String teks) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, teks));
            toast("Disalin");
        }
    }

    /** Pasang menu bawah. tabAktif = salah satu TAB_..., atau 0 kalau tidak ada yang aktif. */
    protected void siapkanNav(int tabAktif) {
        pasang(R.id.navBeranda, tabAktif == TAB_BERANDA, MainActivity.class);
        pasang(R.id.navAcara, tabAktif == TAB_ACARA, DetailAcaraActivity.class);
        pasang(R.id.navTamu, tabAktif == TAB_TAMU, TamuActivity.class);
        pasang(R.id.navProfil, tabAktif == TAB_PROFIL, ProfilActivity.class);
    }

    private void pasang(int id, boolean aktif, final Class<?> tujuan) {
        TextView tv = findViewById(id);
        if (tv == null) {
            return;
        }
        if (aktif) {
            tv.setTextColor(getResources().getColor(R.color.ink, getTheme()));
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
            tv.setCompoundDrawablesWithIntrinsicBounds(R.drawable.dot, 0, 0, 0);
        }
        tv.setOnClickListener(v -> bukaTab(tujuan));
    }

    protected void bukaTab(Class<?> tujuan) {
        if (tujuan.equals(getClass())) {
            return;
        }
        Intent i = new Intent(this, tujuan);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(i);
        if (!(this instanceof MainActivity)) {
            finish();
        }
    }
}
