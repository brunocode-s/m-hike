package com.example.mhike.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mhike.MainActivity;
import com.example.mhike.data.HikeDao;
import com.example.mhike.models.Hike;
import com.example.mhike.R;

public class ConfirmHikeActivity extends AppCompatActivity {

    private TextView tvSummary;
    private Button btnEdit, btnSave;
    private HikeDao hikeDao;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_hike);

        tvSummary = findViewById(R.id.tvSummary);
        btnEdit = findViewById(R.id.btnEdit);
        btnSave = findViewById(R.id.btnSave);
        hikeDao = new HikeDao(this);

        Intent intent = getIntent();
        final Hike h = new Hike();
        h.name = intent.getStringExtra("hike_name");
        h.location = intent.getStringExtra("hike_location");
        h.dateIso = intent.getStringExtra("hike_date");
        h.parking = intent.getStringExtra("hike_parking");
        h.length = intent.getDoubleExtra("hike_length", 0.0);
        h.difficulty = intent.getStringExtra("hike_difficulty");
        h.description = intent.getStringExtra("hike_description");
        h.terrain = intent.getStringExtra("hike_terrain");
        h.estimatedTime = intent.getStringExtra("hike_estimated_time");

        String summary = "Name: " + h.name + "\n" +
                "Location: " + h.location + "\n" +
                "Date: " + h.dateIso + "\n" +
                "Parking: " + h.parking + "\n" +
                "Length: " + h.length + "\n" +
                "Difficulty: " + h.difficulty + "\n" +
                "Description: " + (h.description == null ? "" : h.description) + "\n" +
                "Terrain: " + (h.terrain == null ? "" : h.terrain) + "\n" +
                "Estimated time: " + (h.estimatedTime == null ? "" : h.estimatedTime) + "\n";

        tvSummary.setText(summary);

        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, AddHikeActivity.class);
            i.putExtra("edit_mode", true);
            i.putExtra("hike_name", h.name);
            i.putExtra("hike_location", h.location);
            i.putExtra("hike_date", h.dateIso);
            i.putExtra("hike_parking", h.parking);
            i.putExtra("hike_length", h.length);
            i.putExtra("hike_difficulty", h.difficulty);
            i.putExtra("hike_description", h.description);
            i.putExtra("hike_terrain", h.terrain);
            i.putExtra("hike_estimated_time", h.estimatedTime);
            startActivity(i);
            finish();
        });

        btnSave.setOnClickListener(v -> {
            long id = hikeDao.insert(h);
            if (id > 0) {
                Toast.makeText(this, "Hike saved", Toast.LENGTH_SHORT).show();

                // Go to MainActivity and clear the back stack
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);

                // Close ConfirmHikeActivity
                finish();
            } else {
                Toast.makeText(this, "Error saving hike", Toast.LENGTH_SHORT).show();
            }
        });

    }
}
