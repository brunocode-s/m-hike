package com.example.mhike.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.models.Hike;
import com.example.mhike.data.HikeDao;
import com.example.mhike.ui.AddHikeActivity;
import com.example.mhike.ui.HikeDetailActivity;

import java.util.ArrayList;
import java.util.List;

public class HikeListAdapter extends RecyclerView.Adapter<HikeListAdapter.VH> {

    private final List<Hike> items;         // current displayed items
    private final List<Hike> allItems;      // source master list
    private final Context ctx;
    private final HikeDao dao;

    public HikeListAdapter(Context ctx, List<Hike> initialItems) {
        this.ctx = ctx;
        this.dao = new HikeDao(ctx);
        this.items = new ArrayList<>();
        this.allItems = new ArrayList<>();
        if (initialItems != null) {
            this.items.addAll(initialItems);
            this.allItems.addAll(initialItems);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_hike_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Hike h = items.get(position);
        holder.tvName.setText(h.name);
        holder.tvMeta.setText(h.location + " • " + h.dateIso + " • " + h.difficulty);
        holder.tvBadgeLength.setText(String.format("%.1f km", h.length));
        holder.tvBadgeParking.setText("Parking: " + h.parking);

        // click row to open detail
        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(ctx, HikeDetailActivity.class);
            i.putExtra("hike_id", h.id);
            ctx.startActivity(i);
        });

        holder.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(ctx, AddHikeActivity.class);
            i.putExtra("edit_mode", true);
            i.putExtra("hike_id", h.id);
            i.putExtra("hike_name", h.name);
            i.putExtra("hike_location", h.location);
            i.putExtra("hike_date", h.dateIso);
            i.putExtra("hike_parking", h.parking);
            i.putExtra("hike_length", h.length);
            i.putExtra("hike_difficulty", h.difficulty);
            i.putExtra("hike_description", h.description);
            i.putExtra("hike_terrain", h.terrain);
            i.putExtra("hike_estimated_time", h.estimatedTime);
            ctx.startActivity(i);
        });

        holder.btnDelete.setOnClickListener(v -> {
            dao.delete(h.id);
            // remove from both lists
            int idx = items.indexOf(h);
            items.remove(idx);
            allItems.remove(h);
            notifyItemRemoved(idx);
            notifyItemRangeChanged(idx, items.size());
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Replace displayed list (called after filtering) */
    public void updateList(List<Hike> newList) {
        items.clear();
        if (newList != null) items.addAll(newList);
        notifyDataSetChanged();
    }

    /** Reset master list (call when underlying DB changed) */
    public void setMasterList(List<Hike> newMaster) {
        allItems.clear();
        if (newMaster != null) allItems.addAll(newMaster);
        updateList(newMaster);
    }

    /** Return master list (for filtering from activity) */
    public List<Hike> getMasterList() { return new ArrayList<>(allItems); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvMeta, tvBadgeLength, tvBadgeParking;
        Button btnEdit, btnDelete;
        ImageView ivIcon;
        VH(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvName = itemView.findViewById(R.id.tvHikeName);
            tvMeta = itemView.findViewById(R.id.tvHikeMeta);
            tvBadgeLength = itemView.findViewById(R.id.tvBadgeLength);
            tvBadgeParking = itemView.findViewById(R.id.tvBadgeParking);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
