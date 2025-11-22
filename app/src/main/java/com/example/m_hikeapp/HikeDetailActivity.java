package com.example.m_hikeapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class HikeDetailActivity extends AppCompatActivity {

    private ImageView hikeImageView;
    private TextView hikeNameTextView;
    private TextView locationTextView;
    private TextView dateTextView;
    private TextView parkingTextView;
    private TextView lengthTextView;
    private TextView difficultyTextView;
    private TextView descriptionTextView;
    private TextView trailConditionTextView;
    private TextView recommendedGearTextView;
    private Button editButton;
    private Button deleteButton;
    private Button addObservationButton;
    private RecyclerView observationsRecyclerView;

    private DatabaseHelper dbHelper;
    private long hikeId;
    private List<Observation> observations;
    private ObservationAdapter observationAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        dbHelper = new DatabaseHelper(this);
        hikeId = getIntent().getLongExtra("hike_id", -1);

        hikeImageView = findViewById(R.id.hikeImageView);
        hikeNameTextView = findViewById(R.id.hikeNameTextView);
        locationTextView = findViewById(R.id.locationTextView);
        dateTextView = findViewById(R.id.dateTextView);
        parkingTextView = findViewById(R.id.parkingTextView);
        lengthTextView = findViewById(R.id.lengthTextView);
        difficultyTextView = findViewById(R.id.difficultyTextView);
        descriptionTextView = findViewById(R.id.descriptionTextView);
        trailConditionTextView = findViewById(R.id.trailConditionTextView);
        recommendedGearTextView = findViewById(R.id.recommendedGearTextView);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);
        addObservationButton = findViewById(R.id.addObservationButton);
        observationsRecyclerView = findViewById(R.id.observationsRecyclerView);

        observations = new ArrayList<>();
        observationAdapter = new ObservationAdapter(observations);
        observationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        observationsRecyclerView.setAdapter(observationAdapter);

        loadHikeDetails();
        loadObservations();

        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(HikeDetailActivity.this, AddHikeActivity.class);
            intent.putExtra("hike_id", hikeId);
            startActivity(intent);
        });

        deleteButton.setOnClickListener(v -> new AlertDialog.Builder(HikeDetailActivity.this)
                .setTitle("Delete Hike")
                .setMessage("Are you sure you want to delete this hike and all its observations?")
                .setPositiveButton("Yes", (dialog, which) -> deleteHike())
                .setNegativeButton("No", null)
                .show());

        addObservationButton.setOnClickListener(v -> {
            Intent intent = new Intent(HikeDetailActivity.this, AddObservationActivity.class);
            intent.putExtra("hike_id", hikeId);
            startActivity(intent);
        });
    }

    private void loadHikeDetails() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_HIKES,
                null, DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(hikeId)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            hikeNameTextView.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)));
            locationTextView.setText("Location: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOCATION)));
            dateTextView.setText("Date: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)));
            parkingTextView.setText("Parking: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING)));
            lengthTextView.setText("Length: " + cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LENGTH)) + " km");
            difficultyTextView.setText("Difficulty: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY)));
            descriptionTextView.setText("Description: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)));
            trailConditionTextView.setText("Trail Condition: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TRAIL_CONDITION)));
            recommendedGearTextView.setText("Recommended Gear: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RECOMMENDED_GEAR)));
            String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IMAGE_PATH));
            if (imagePath != null && !imagePath.isEmpty()) {
                Glide.with(this).load(imagePath).into(hikeImageView);
            }
            cursor.close();
        }
    }

    private void loadObservations() {
        observations.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_OBSERVATIONS,
                null, DatabaseHelper.COLUMN_HIKE_ID + " = ?", new String[]{String.valueOf(hikeId)}, null, null, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Observation observation = new Observation();
                observation.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OBSERVATION_ID)));
                observation.setObservation(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_OBSERVATION)));
                observation.setTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIME)));
                observation.setComments(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COMMENTS)));
                observation.setHikeId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_HIKE_ID)));
                observations.add(observation);
            }
            cursor.close();
        }
        observationAdapter.notifyDataSetChanged();
    }

    private void deleteHike() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_OBSERVATIONS, DatabaseHelper.COLUMN_HIKE_ID + " = ?", new String[]{String.valueOf(hikeId)});
        int rowsDeleted = db.delete(DatabaseHelper.TABLE_HIKES, DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(hikeId)});
        if (rowsDeleted > 0) {
            Toast.makeText(this, "Hike deleted successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error deleting hike", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikeDetails();
        loadObservations();
    }
}
