package com.example.mhike.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.inputmethod.InputMethodManager;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mhike.models.Hike;
import com.example.mhike.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddHikeActivity extends AppCompatActivity {

    // text fields
    private TextInputEditText etName, etLocation, etLength, etDescription, etTerrain, etEstimatedTime, etDate;
    // parking toggle
    private MaterialButtonToggleGroup toggleParking;
    private MaterialButton btnParkingYes, btnParkingNo;
    // difficulty dropdown
    private MaterialAutoCompleteTextView actvDifficulty;
    private ArrayAdapter<CharSequence> difficultyAdapter;
    // preview button
    private Button btnPreview;

    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat isoDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        // find views
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etLength = findViewById(R.id.etLength);
        etDescription = findViewById(R.id.etDescription);
        etTerrain = findViewById(R.id.etTerrain);
        etEstimatedTime = findViewById(R.id.etEstimatedTime);

        etDate = findViewById(R.id.etDate);

        toggleParking = findViewById(R.id.toggleParking);
        btnParkingYes = findViewById(R.id.btnParkingYes);
        btnParkingNo = findViewById(R.id.btnParkingNo);

        actvDifficulty = findViewById(R.id.actvDifficulty);

        btnPreview = findViewById(R.id.btnPreview);

        // --- Difficulty adapter: prefer resource array, fallback to inline options (no placeholder) ---
        try {
            difficultyAdapter = ArrayAdapter.createFromResource(
                    this, R.array.difficulty_array, android.R.layout.simple_list_item_1);
        } catch (Exception ex) {
            // fallback without placeholder
            String[] fallback = new String[]{"Easy", "Moderate", "Hard"};
            difficultyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, fallback);
        }
        actvDifficulty.setAdapter(difficultyAdapter);
        actvDifficulty.setThreshold(0); // show immediately

        // show dropdown on click / focus / touch — makes it behave like a spinner
        actvDifficulty.setOnClickListener(v -> actvDifficulty.showDropDown());
        actvDifficulty.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) actvDifficulty.showDropDown();
        });
        actvDifficulty.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                actvDifficulty.showDropDown();
                // hide keyboard if it's about to appear
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(actvDifficulty.getWindowToken(), 0);
            }
            return false;
        });

        // default date = today
        etDate.setText(isoDate.format(calendar.getTime()));

        // prefill if edit mode
        Intent in = getIntent();
        if (in != null && in.getBooleanExtra("edit_mode", false)) {
            etName.setText(in.getStringExtra("hike_name"));
            etLocation.setText(in.getStringExtra("hike_location"));
            etDate.setText(in.getStringExtra("hike_date"));

            String parking = in.getStringExtra("hike_parking");
            if (parking != null) {
                if ("Yes".equalsIgnoreCase(parking) || parking.toLowerCase().contains("available")) {
                    toggleParking.check(btnParkingYes.getId());
                } else if ("No".equalsIgnoreCase(parking) || parking.toLowerCase().contains("not")) {
                    toggleParking.check(btnParkingNo.getId());
                }
            }

            etLength.setText(String.valueOf(in.getDoubleExtra("hike_length", 0.0)));

            String diff = in.getStringExtra("hike_difficulty");
            if (diff != null) actvDifficulty.setText(diff, false);

            etDescription.setText(in.getStringExtra("hike_description"));
            etTerrain.setText(in.getStringExtra("hike_terrain"));
            etEstimatedTime.setText(in.getStringExtra("hike_estimated_time"));
        }

        // open DatePicker when date field is clicked
        etDate.setOnClickListener(v -> {
            new DatePickerDialog(AddHikeActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        etDate.setText(isoDate.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // preview -> validate -> pass to ConfirmHikeActivity
        btnPreview.setOnClickListener(v -> {
            if (validateInputs()) {
                Hike h = collectHikeFromForm();
                Intent i = new Intent(this, ConfirmHikeActivity.class);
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
            }
        });
    }

    private boolean validateInputs() {
        boolean ok = true;

        if (TextUtils.isEmpty(etName.getText())) {
            etName.setError("Name is required");
            ok = false;
        }

        if (TextUtils.isEmpty(etLocation.getText())) {
            etLocation.setError("Location is required");
            ok = false;
        }

        if (TextUtils.isEmpty(etDate.getText())) {
            Toast.makeText(this, "Date is required", Toast.LENGTH_SHORT).show();
            ok = false;
        }

        String lengthStr = etLength.getText().toString().trim();
        if (TextUtils.isEmpty(lengthStr)) {
            etLength.setError("Length is required");
            ok = false;
        } else {
            try {
                double val = Double.parseDouble(lengthStr);
                if (val <= 0) {
                    etLength.setError("Enter positive number");
                    ok = false;
                }
            } catch (NumberFormatException ex) {
                etLength.setError("Invalid number");
                ok = false;
            }
        }

        // parking selection (MaterialButtonToggleGroup)
        int checkedParkingId = toggleParking.getCheckedButtonId();
        if (checkedParkingId == View.NO_ID) {
            Toast.makeText(this, "Select parking availability", Toast.LENGTH_SHORT).show();
            ok = false;
        }

        // difficulty validation: simple non-empty check (no placeholder)
        String difficultyText = actvDifficulty.getText().toString().trim();
        if (TextUtils.isEmpty(difficultyText)) {
            Toast.makeText(this, "Select difficulty", Toast.LENGTH_SHORT).show();
            ok = false;
        }

        return ok;
    }

    private Hike collectHikeFromForm() {
        Hike h = new Hike();
        h.name = etName.getText().toString().trim();
        h.location = etLocation.getText().toString().trim();
        h.dateIso = etDate.getText().toString().trim();

        int checkedParkingId = toggleParking.getCheckedButtonId();
        if (checkedParkingId != View.NO_ID) {
            View checked = findViewById(checkedParkingId);
            if (checked instanceof MaterialButton) {
                h.parking = ((MaterialButton) checked).getText().toString();
            } else {
                h.parking = "Unknown";
            }
        } else {
            h.parking = "Unknown";
        }

        h.length = Double.parseDouble(etLength.getText().toString().trim());
        h.difficulty = actvDifficulty.getText().toString().trim();
        h.description = etDescription.getText().toString().trim();
        h.terrain = etTerrain.getText().toString().trim();
        h.estimatedTime = etEstimatedTime.getText().toString().trim();
        return h;
    }
}
