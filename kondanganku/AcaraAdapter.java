package com.example.kondanganku;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Daftar acara di halaman Profil (ketuk untuk menjadikan acara aktif). */
public class AcaraAdapter extends RecyclerView.Adapter<AcaraAdapter.VH> {

    public interface OnItemClick {
        void onClick(Acara acara);
    }

    private final List<Acara> items;
    private final OnItemClick listener;
    private int aktifId = 0;

    public AcaraAdapter(List<Acara> items, OnItemClick listener) {
        this.items = items;
        this.listener = listener;
    }

    public void setAktifId(int id) {
        this.aktifId = id;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_acara, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Acara a = items.get(position);
        h.tvJudul.setText(a.judul);
        h.tvWaktu.setText(Fmt.tanggal(a.tanggal, true) + " · " + Fmt.jam(a.jam) + " WIB");
        h.tvAktif.setVisibility(a.id == aktifId ? View.VISIBLE : View.GONE);
        h.itemView.setOnClickListener(v -> listener.onClick(a));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvJudul, tvWaktu, tvAktif;

        VH(@NonNull View v) {
            super(v);
            tvJudul = v.findViewById(R.id.tvJudul);
            tvWaktu = v.findViewById(R.id.tvWaktu);
            tvAktif = v.findViewById(R.id.tvAktif);
        }
    }
}
