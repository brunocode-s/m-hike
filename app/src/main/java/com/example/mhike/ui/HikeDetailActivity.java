package com.example.mhike.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.data.HikeDao;
import com.example.mhike.data.ObservationDao;
import com.example.mhike.models.Hike;
import com.example.mhike.models.Observation;

import java.util.List;

public class HikeDetailActivity extends AppCompatActivity {

    private TextView tvName, tvMeta, tvDesc;
    private RecyclerView rvObservations;
    private Button btnAddObs;
    private HikeDao hikeDao;
    private ObservationDao obsDao;
    private long hikeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        tvName = findViewById(R.id.tvDetailName);
        tvMeta = findViewById(R.id.tvDetailMeta);
        tvDesc = findViewById(R.id.tvDetailDesc);
        rvObservations = findViewById(R.id.rvObservations);
        btnAddObs = findViewById(R.id.btnAddObservation);

        hikeDao = new HikeDao(this);
        obsDao = new ObservationDao(this);

        hikeId = getIntent().getLongExtra("hike_id", -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Hike h = hikeDao.getById(hikeId);
        tvName.setText(h.name);
        tvMeta.setText(h.location + " • " + h.dateIso + " • " + h.difficulty + " • " + h.length + " km");
        tvDesc.setText(h.description == null ? "" : h.description);

        btnAddObs.setOnClickListener(v -> {
            Intent i = new Intent(this, AddObservationActivity.class);
            i.putExtra("hike_id", hikeId);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Observation> list = obsDao.getByHikeId(hikeId);
        rvObservations.setLayoutManager(new LinearLayoutManager(this));
        rvObservations.setAdapter(new com.example.mhike.adapters.ObservationAdapter(this, list));
    }
}
