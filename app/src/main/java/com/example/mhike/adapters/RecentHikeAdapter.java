package com.example.mhike.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.models.Hike;
import com.example.mhike.ui.HikeDetailActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class RecentHikeAdapter extends RecyclerView.Adapter<RecentHikeAdapter.VH> {

    private final Context ctx;
    private final List<Hike> items;

    public RecentHikeAdapter(Context ctx, List<Hike> items) {
        this.ctx = ctx;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_hike, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        if (position < 0 || position >= items.size()) return;
        final Hike h = items.get(position);
        if (h == null) {
            holder.tvName.setText("");
            holder.tvMeta.setText("");
            holder.btnOpen.setOnClickListener(null);
            return;
        }

        holder.tvName.setText(h.name != null ? h.name : "");
        String difficulty = (h.difficulty != null && !h.difficulty.isEmpty()) ? h.difficulty : "—";
        holder.tvMeta.setText(String.format(Locale.getDefault(), "%.1f km • %s", h.length, difficulty));

        holder.btnOpen.setOnClickListener(v -> {
            Intent i = new Intent(ctx, HikeDetailActivity.class);
            i.putExtra("hike_id", h.id);
            if (!(ctx instanceof android.app.Activity)) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Replace adapter data with `recent` and notify changes using DiffUtil.
     */
    public void updateData(List<Hike> recent) {
        List<Hike> newList = recent != null ? new ArrayList<>(recent) : new ArrayList<>();

        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override public int getOldListSize() { return items.size(); }
            @Override public int getNewListSize() { return newList.size(); }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                Hike oldH = items.get(oldItemPosition);
                Hike newH = newList.get(newItemPosition);
                return oldH != null && newH != null && Objects.equals(oldH.id, newH.id);
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                Hike oldH = items.get(oldItemPosition);
                Hike newH = newList.get(newItemPosition);
                if (oldH == null && newH == null) return true;
                if (oldH == null || newH == null) return false;
                return Objects.equals(oldH.name, newH.name)
                        && oldH.length == newH.length
                        && Objects.equals(oldH.difficulty, newH.difficulty);
            }
        });

        items.clear();
        items.addAll(newList);
        diffResult.dispatchUpdatesTo(this);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvMeta;
        Button btnOpen;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvRecentName);
            tvMeta = itemView.findViewById(R.id.tvRecentMeta);
            btnOpen = itemView.findViewById(R.id.btnOpenHike);
        }
    }
}
