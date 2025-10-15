package com.example.mhike;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.adapters.RecentHikeAdapter;
import com.example.mhike.data.HikeDao;
import com.example.mhike.models.Hike;
import com.example.mhike.ui.AddHikeActivity;
import com.example.mhike.ui.HikeListActivity;
import com.example.mhike.ui.SettingsActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * MainActivity for M-Hike.
 * - Shows hero + quick stats + recent hikes
 * - Hooks up Add buttons and FAB to open AddHikeActivity
 * - Reuses adapter and updates its data on resume
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MHike";

    private MaterialButton btnAddHike;
    private MaterialButton btnSeeAll;
    private MaterialButton btnAddFirstHike;
    private MaterialButton btnViewHikes;
    private MaterialButton btnSettings;

    private TextView tvTotalHikes;
    private TextView tvTotalDistance;
    private RecyclerView rvRecent;

    private View emptyState;

    private HikeDao hikeDao;
    private RecentHikeAdapter recentAdapter;
    private ExtendedFloatingActionButton fabAddHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // App bar
        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        setSupportActionBar(topAppBar);

        // --- find views ---
        btnAddHike = findViewById(R.id.btnAddHike);
        btnAddFirstHike = findViewById(R.id.btnAddFirstHike);
        btnViewHikes = findViewById(R.id.btnViewHikes);
        btnSettings = findViewById(R.id.btnSettings);
        btnSeeAll = findViewById(R.id.btnSeeAll);


        tvTotalHikes = findViewById(R.id.tvTotalHikes);
        tvTotalDistance = findViewById(R.id.tvTotalDistance);
        rvRecent = findViewById(R.id.rvRecentHikes);

        fabAddHike = findViewById(R.id.fabAddHike);
        emptyState = findViewById(R.id.emptyState);

        hikeDao = new HikeDao(this);

        // --- Recycler setup (horizontal recent hikes) ---
        if (rvRecent != null) {
            rvRecent.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }

        // create adapter once with empty list (we'll update later)
        if (recentAdapter == null) {
            recentAdapter = new RecentHikeAdapter(this, new ArrayList<>());
            if (rvRecent != null) rvRecent.setAdapter(recentAdapter);
        }

        // --- Defensive setup & listeners for primary buttons ---
        setupAddButton();
        setupAddFirstButton();
        setupViewAndSettingsButtons();

        // --- FAB setup (bring to front, debug touch, click) ---
        setupFab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshMainData();
    }

    // ---------- UI wiring helpers ----------

    private void setupAddButton() {
        if (btnAddHike == null) return;

        try {
            btnAddHike.setEnabled(true);
            btnAddHike.setClickable(true);
            btnAddHike.setFocusable(true);
            btnAddHike.setFocusableInTouchMode(true);
            btnAddHike.bringToFront();
            btnAddHike.setElevation(12f);
        } catch (Exception ex) {
            Log.w(TAG, "Failed to configure btnAddHike", ex);
        }

        btnAddHike.setOnTouchListener((v, event) -> {
            Log.d(TAG, "TOUCH on btnAddHike action=" + event.getAction());
            return false;
        });

        btnAddHike.setOnClickListener(v -> {
            Log.d(TAG, "btnAddHike clicked");
            Toast.makeText(MainActivity.this, "Add Hike clicked", Toast.LENGTH_SHORT).show();
            try {
                startActivity(new Intent(MainActivity.this, AddHikeActivity.class));
            } catch (Exception ex) {
                Log.e(TAG, "Failed to start AddHikeActivity", ex);
                Toast.makeText(MainActivity.this, "Failed to open Add Hike: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupAddFirstButton() {
        if (btnAddFirstHike == null) return;

        btnAddFirstHike.setOnClickListener(v -> {
            Log.d(TAG, "btnAddFirstHike clicked");
            Toast.makeText(MainActivity.this, "Add first hike", Toast.LENGTH_SHORT).show();
            try {
                startActivity(new Intent(MainActivity.this, AddHikeActivity.class));
            } catch (Exception ex) {
                Log.e(TAG, "Failed to start AddHikeActivity from empty state", ex);
                Toast.makeText(MainActivity.this, "Failed to open Add Hike: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupViewAndSettingsButtons() {
        if (btnViewHikes != null) {
            btnViewHikes.setOnClickListener(v -> {
                Log.d(TAG, "btnViewHikes clicked");
                startActivity(new Intent(MainActivity.this, HikeListActivity.class));
            });
        }

        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                Log.d(TAG, "btnSettings clicked");
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            });
        }

        if (btnSeeAll != null) {
            btnSeeAll.setOnClickListener(v -> {
                Log.d(TAG, "btnSeeAll clicked");
                try {
                    startActivity(new Intent(MainActivity.this, HikeListActivity.class));
                } catch (Exception ex) {
                    Log.e(TAG, "Failed to open HikeListActivity from See All", ex);
                    Toast.makeText(MainActivity.this, "Unable to open list: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

    }

    private void setupFab() {
        if (fabAddHike == null) return;

        try {
            fabAddHike.setEnabled(true);
            fabAddHike.setClickable(true);
            fabAddHike.setFocusable(true);
            fabAddHike.setFocusableInTouchMode(true);
            fabAddHike.bringToFront();
            fabAddHike.setElevation(12f);
        } catch (Exception ex) {
            Log.w(TAG, "Failed to configure FAB", ex);
        }

        // touch logger to help determine if touches reach the FAB
        fabAddHike.setOnTouchListener((v, event) -> {
            Log.d(TAG, "TOUCH on fabAddHike action=" + event.getAction());
            return false; // allow normal click processing
        });

        fabAddHike.setOnClickListener(v -> {
            Log.d(TAG, "fabAddHike clicked");
            Toast.makeText(MainActivity.this, "FAB clicked — opening AddHike", Toast.LENGTH_SHORT).show();
            try {
                startActivity(new Intent(MainActivity.this, AddHikeActivity.class));
            } catch (Exception ex) {
                Log.e(TAG, "Failed to start AddHikeActivity from FAB", ex);
                Toast.makeText(MainActivity.this, "Failed to open Add Hike: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------- Data refresh ----------

    private void refreshMainData() {
        List<Hike> all;
        try {
            all = hikeDao.getAll();
            if (all == null) all = new ArrayList<>();
        } catch (Exception ex) {
            Log.e(TAG, "Failed to load hikes from DAO", ex);
            all = new ArrayList<>();
        }

        // total hikes
        int totalHikes = all.size();
        if (tvTotalHikes != null) tvTotalHikes.setText(String.valueOf(totalHikes));

        // total distance (locale-aware formatting)
        double totalDistance = 0.0;
        for (Hike h : all) {
            if (h != null) totalDistance += h.length;
        }
        if (tvTotalDistance != null) {
            tvTotalDistance.setText(String.format(Locale.getDefault(), "%.1f km", totalDistance));
        }

        // sort by timestamp string (createdAtIso preferred, fallback to dateIso) descending
        List<Hike> copy = new ArrayList<>(all);
        Collections.sort(copy, new Comparator<Hike>() {
            @Override
            public int compare(Hike o1, Hike o2) {
                String t1 = (o1 != null) ? (o1.createdAtIso != null ? o1.createdAtIso : o1.dateIso) : "";
                String t2 = (o2 != null) ? (o2.createdAtIso != null ? o2.createdAtIso : o2.dateIso) : "";
                if (t1 == null) t1 = "";
                if (t2 == null) t2 = "";
                return t2.compareTo(t1); // descending
            }
        });

        // pick top 3 recent
        List<Hike> recent = new ArrayList<>();
        for (int i = 0; i < copy.size() && i < 3; i++) recent.add(copy.get(i));

        // update adapter data (prefer adapter.updateData to avoid re-creating)
        if (recentAdapter != null) {
            try {
                // If your adapter implements updateData(List<Hike>) use it:
                recentAdapter.updateData(recent);
            } catch (NoSuchMethodError e) {
                // fallback: re-create adapter if updateData isn't available
                Log.w(TAG, "RecentHikeAdapter.updateData not available; replacing adapter", e);
                recentAdapter = new RecentHikeAdapter(this, recent);
                if (rvRecent != null) rvRecent.setAdapter(recentAdapter);
            } catch (Exception ex) {
                // As a safe fallback, replace adapter
                Log.w(TAG, "Failed to update recentAdapter, recreating.", ex);
                recentAdapter = new RecentHikeAdapter(this, recent);
                if (rvRecent != null) rvRecent.setAdapter(recentAdapter);
            }
        } else {
            recentAdapter = new RecentHikeAdapter(this, recent);
            if (rvRecent != null) rvRecent.setAdapter(recentAdapter);
        }

        // toggle empty state visibility
        if (emptyState != null) {
            emptyState.setVisibility(all.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
}
