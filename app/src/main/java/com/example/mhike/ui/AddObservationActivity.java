package com.example.mhike.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mhike.R;
import com.example.mhike.data.ObservationDao;
import com.example.mhike.models.Observation;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddObservationActivity extends AppCompatActivity {

    private EditText etObservation, etComments;
    private TextView tvObservedAt;
    private Button btnPickDate, btnSave;
    private ObservationDao obsDao;
    private long hikeId;
    private boolean editMode = false;
    private long obsId = -1;
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat isoDateTime = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_observation);

        etObservation = findViewById(R.id.etObservation);
        etComments = findViewById(R.id.etObsComments);
        tvObservedAt = findViewById(R.id.tvObservedAt);
        btnPickDate = findViewById(R.id.btnPickDateObs);
        btnSave = findViewById(R.id.btnSaveObs);

        obsDao = new ObservationDao(this);

        hikeId = getIntent().getLongExtra("hike_id", -1);
        editMode = getIntent().getBooleanExtra("edit_mode", false);

        if (editMode) {
            obsId = getIntent().getLongExtra("obs_id", -1);
            etObservation.setText(getIntent().getStringExtra("obs_text"));
            etComments.setText(getIntent().getStringExtra("obs_comments"));
            tvObservedAt.setText(getIntent().getStringExtra("obs_time"));
        } else {
            tvObservedAt.setText(isoDateTime.format(calendar.getTime()));
        }

        btnPickDate.setOnClickListener(v -> {
            new DatePickerDialog(AddObservationActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        tvObservedAt.setText(isoDateTime.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        btnSave.setOnClickListener(v -> {
            if (TextUtils.isEmpty(etObservation.getText())) {
                etObservation.setError("Observation required");
                return;
            }
            Observation o = new Observation();
            o.hikeId = hikeId;
            o.observationText = etObservation.getText().toString().trim();
            o.observedAtIso = tvObservedAt.getText().toString();
            o.comments = etComments.getText().toString().trim();
            if (editMode) {
                o.id = obsId;
                int rows = obsDao.update(o);
                if (rows > 0) {
                    Toast.makeText(this, "Observation updated", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                }
            } else {
                long id = obsDao.insert(o);
                if (id > 0) {
                    Toast.makeText(this, "Observation saved", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}

