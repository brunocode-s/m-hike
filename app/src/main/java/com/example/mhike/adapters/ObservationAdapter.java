package com.example.mhike.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.data.ObservationDao;
import com.example.mhike.models.Observation;
import com.example.mhike.ui.AddObservationActivity;

import java.util.List;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.VH> {

    private final List<Observation> items;
    private final Context ctx;
    private final ObservationDao dao;

    public ObservationAdapter(Context ctx, List<Observation> items) {
        this.ctx = ctx;
        this.items = items;
        this.dao = new ObservationDao(ctx);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_observation_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Observation o = items.get(position);
        holder.tvText.setText(o.observationText);
        holder.tvTime.setText(o.observedAtIso);
        holder.tvComments.setText(o.comments == null ? "" : o.comments);

        holder.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(ctx, AddObservationActivity.class);
            i.putExtra("edit_mode", true);
            i.putExtra("obs_id", o.id);
            i.putExtra("hike_id", o.hikeId);
            i.putExtra("obs_text", o.observationText);
            i.putExtra("obs_time", o.observedAtIso);
            i.putExtra("obs_comments", o.comments);
            ctx.startActivity(i);
        });

        holder.btnDelete.setOnClickListener(v -> {
            dao.delete(o.id);
            items.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, items.size());
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvText, tvTime, tvComments;
        Button btnEdit, btnDelete;
        VH(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tvObsText);
            tvTime = itemView.findViewById(R.id.tvObsTime);
            tvComments = itemView.findViewById(R.id.tvObsComments);
            btnEdit = itemView.findViewById(R.id.btnEditObs);
            btnDelete = itemView.findViewById(R.id.btnDeleteObs);
        }
    }
}
