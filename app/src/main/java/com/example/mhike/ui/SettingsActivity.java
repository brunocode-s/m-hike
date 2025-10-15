package com.example.mhike.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.mhike.R;
import com.example.mhike.data.HikeDao;
import com.example.mhike.data.ObservationDao;
import com.example.mhike.models.Hike;
import com.example.mhike.models.Observation;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private Button btnReset, btnExport;
    private HikeDao hikeDao;
    private ObservationDao obsDao;

    private final ActivityResultContracts.RequestPermission perm = new ActivityResultContracts.RequestPermission();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        btnReset = findViewById(R.id.btnResetDb);
        btnExport = findViewById(R.id.btnExportCsv);
        hikeDao = new HikeDao(this);
        obsDao = new ObservationDao(this);

        btnReset.setOnClickListener(v -> {
            hikeDao.resetDatabase();
            Toast.makeText(this, "Database cleared", Toast.LENGTH_SHORT).show();
        });

        btnExport.setOnClickListener(v -> {
            // Request WRITE_EXTERNAL_STORAGE if needed (pre-Android 11). For simplicity, export to app files dir.
            exportCsv();
        });
    }

    private void exportCsv() {
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) dir = getFilesDir();
            File out = new File(dir, "mhike_export.csv");
            FileWriter fw = new FileWriter(out);

            // write header
            fw.append("hike_id,hike_name,location,date,parking,length,difficulty,description,terrain,estimated_time\n");
            List<Hike> hikes = hikeDao.getAll();
            for (Hike h: hikes) {
                fw.append(String.valueOf(h.id)).append(",");
                fw.append(escapeCsv(h.name)).append(",");
                fw.append(escapeCsv(h.location)).append(",");
                fw.append(escapeCsv(h.dateIso)).append(",");
                fw.append(escapeCsv(h.parking)).append(",");
                fw.append(String.valueOf(h.length)).append(",");
                fw.append(escapeCsv(h.difficulty)).append(",");
                fw.append(escapeCsv(h.description)).append(",");
                fw.append(escapeCsv(h.terrain)).append(",");
                fw.append(escapeCsv(h.estimatedTime)).append("\n");
            }

            // Observations
            fw.append("\nobserv_id,hike_id,observation,observed_at,comments\n");
            for (Hike h: hikes) {
                List<Observation> obs = obsDao.getByHikeId(h.id);
                for (Observation o: obs) {
                    fw.append(String.valueOf(o.id)).append(",");
                    fw.append(String.valueOf(o.hikeId)).append(",");
                    fw.append(escapeCsv(o.observationText)).append(",");
                    fw.append(escapeCsv(o.observedAtIso)).append(",");
                    fw.append(escapeCsv(o.comments)).append("\n");
                }
            }

            fw.flush();
            fw.close();
            Toast.makeText(this, "Exported to " + out.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception ex) {
            Toast.makeText(this, "Export failed: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
