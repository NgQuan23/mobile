package com.example.m_hikeapp;

import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddObservationActivity extends AppCompatActivity {

    private EditText observationEditText;
    private TextView timeTextView;
    private EditText commentsEditText;
    private Button saveButton;

    private DatabaseHelper dbHelper;
    private long hikeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_observation);

        dbHelper = new DatabaseHelper(this);
        hikeId = getIntent().getLongExtra("hike_id", -1);

        observationEditText = findViewById(R.id.observationEditText);
        timeTextView = findViewById(R.id.timeTextView);
        commentsEditText = findViewById(R.id.commentsEditText);
        saveButton = findViewById(R.id.saveButton);

        timeTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePickerDialog();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveObservation();
            }
        });
    }

    private void showTimePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        timeTextView.setText(hourOfDay + ":" + minute);
                    }
                }, hour, minute, false);
        timePickerDialog.show();
    }

    private void saveObservation() {
        String observation = observationEditText.getText().toString().trim();
        String time = timeTextView.getText().toString().trim();
        String comments = commentsEditText.getText().toString().trim();

        if (observation.isEmpty() || time.equals("Select Time")) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_OBSERVATION, observation);
        values.put(DatabaseHelper.COLUMN_TIME, time);
        values.put(DatabaseHelper.COLUMN_COMMENTS, comments);
        values.put(DatabaseHelper.COLUMN_HIKE_ID, hikeId);

        long newRowId = db.insert(DatabaseHelper.TABLE_OBSERVATIONS, null, values);

        if (newRowId != -1) {
            Toast.makeText(this, "Observation saved successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving observation", Toast.LENGTH_SHORT).show();
        }
    }
}
