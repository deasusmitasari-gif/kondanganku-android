package com.example.kondanganku;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Daftar ucapan dari tamu. */
public class UcapanAdapter extends RecyclerView.Adapter<UcapanAdapter.VH> {

    private final List<Ucapan> items;

    public UcapanAdapter(List<Ucapan> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ucapan, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Ucapan u = items.get(position);
        h.tvNama.setText(u.nama);
        h.tvIsi.setText("“" + u.isi + "”");
        h.tvWaktu.setText(Fmt.tanggalDariWaktu(u.waktu));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvNama, tvIsi, tvWaktu;

        VH(@NonNull View v) {
            super(v);
            tvNama = v.findViewById(R.id.tvNama);
            tvIsi = v.findViewById(R.id.tvIsi);
            tvWaktu = v.findViewById(R.id.tvWaktu);
        }
    }
}
