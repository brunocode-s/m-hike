package com.example.mhike.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.widget.SearchView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.adapters.HikeListAdapter;
import com.example.mhike.data.HikeDao;
import com.example.mhike.models.Hike;
import com.google.android.material.appbar.MaterialToolbar;

import android.view.View;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class HikeListActivity extends AppCompatActivity {

    private RecyclerView rv;
    private TextView tvEmpty;
    private HikeDao hikeDao;
    private HikeListAdapter adapter;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_list);

        toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        rv = findViewById(R.id.rvHikes);
        tvEmpty = findViewById(R.id.tvEmpty);

        hikeDao = new HikeDao(this);
        rv.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes();
    }

    private void loadHikes() {
        List<Hike> hikes = hikeDao.getAll();
        if (hikes.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
            if (adapter == null) {
                adapter = new HikeListAdapter(this, hikes);
                rv.setAdapter(adapter);
            } else {
                adapter.setMasterList(hikes);
            }
        }
    }

    // Inflate menu with SearchView
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_hike_list, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView sv = (SearchView) searchItem.getActionView();
        sv.setQueryHint("Search hikes by name");

        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performFilter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performFilter(newText);
                return true;
            }
        });

        // When SearchView is closed reset list
        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem menuItem) { return true; }
            @Override
            public boolean onMenuItemActionCollapse(MenuItem menuItem) {
                if (adapter != null) adapter.updateList(adapter.getMasterList());
                return true;
            }
        });

        return super.onCreateOptionsMenu(menu);
    }

    private void performFilter(String query) {
        if (adapter == null) return;
        if (query == null || query.trim().isEmpty()) {
            adapter.updateList(adapter.getMasterList());
            return;
        }
        String q = query.trim().toLowerCase();
        List<Hike> filtered = new ArrayList<>();
        for (Hike h : adapter.getMasterList()) {
            if (h.name != null && h.name.toLowerCase().startsWith(q)) {
                filtered.add(h);
            }
        }
        adapter.updateList(filtered);
        if (filtered.isEmpty()) {
            tvEmpty.setText("No matches");
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
        }
    }
}
