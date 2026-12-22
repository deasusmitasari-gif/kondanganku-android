package com.example.kondanganku;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Daftar tamu (kartu putih dengan label status RSVP). */
public class TamuAdapter extends RecyclerView.Adapter<TamuAdapter.VH> {

    public interface OnItemClick {
        void onClick(Tamu tamu);
    }

    private final List<Tamu> items;
    private final OnItemClick listener;

    public TamuAdapter(List<Tamu> items, OnItemClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tamu, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Tamu t = items.get(position);
        h.tvNama.setText(t.nama);
        h.tvNoWa.setText(Fmt.noWa(t.noWa));
        h.tvStatus.setText(t.statusLabel());

        boolean hijau = "hadir".equals(t.statusRsvp) || "mungkin".equals(t.statusRsvp);
        h.tvStatus.setBackgroundResource(hijau ? R.drawable.bg_chip : R.drawable.bg_chip_pink);
        h.tvStatus.setTextColor(h.itemView.getResources().getColor(
                hijau ? R.color.sage : R.color.pink_ink, h.itemView.getContext().getTheme()));

        h.itemView.setOnClickListener(v -> listener.onClick(t));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvNama, tvNoWa, tvStatus;

        VH(@NonNull View v) {
            super(v);
            tvNama = v.findViewById(R.id.tvNama);
            tvNoWa = v.findViewById(R.id.tvNoWa);
            tvStatus = v.findViewById(R.id.tvStatus);
        }
    }
}
