package com.example.m_hikeapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SearchView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView hikesRecyclerView;
    private HikeAdapter hikeAdapter;
    private List<Hike> hikes;
    private DatabaseHelper dbHelper;
    private SearchView searchView;
    private Button logoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        hikes = new ArrayList<>();

        hikesRecyclerView = findViewById(R.id.hikesRecyclerView);
        hikesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        hikeAdapter = new HikeAdapter(this, hikes);
        hikesRecyclerView.setAdapter(hikeAdapter);

        searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadHikes(newText);
                return true;
            }
        });

        logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        FloatingActionButton addHikeButton = findViewById(R.id.addHikeButton);
        addHikeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddHikeActivity.class);
                startActivity(intent);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadHikes(String query) {
        hikes.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            if (query == null || query.trim().isEmpty()) {
                cursor = db.query(DatabaseHelper.TABLE_HIKES, null, null, null, null, null, null);
            } else {
                String selection = DatabaseHelper.COLUMN_NAME + " LIKE ?";
                String[] selectionArgs = new String[]{"%" + query + "%"};
                cursor = db.query(DatabaseHelper.TABLE_HIKES, null, selection, selectionArgs, null, null, null);
            }

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    Hike hike = new Hike();
                    // Các cột bắt buộc - an toàn để sử dụng getColumnIndexOrThrow
                    hike.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
                    hike.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)));
                    hike.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOCATION)));
                    hike.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)));
                    hike.setParking(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING)));
                    hike.setLength(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LENGTH)));
                    hike.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY)));

                    // Các cột tùy chọn/mới - kiểm tra xem chúng có tồn tại không trước khi đọc
                    int descriptionIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_DESCRIPTION);
                    if (descriptionIndex != -1) {
                        hike.setDescription(cursor.getString(descriptionIndex));
                    }

                    int trailConditionIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_TRAIL_CONDITION);
                    if (trailConditionIndex != -1) {
                        hike.setTrailCondition(cursor.getString(trailConditionIndex));
                    }

                    int recommendedGearIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_RECOMMENDED_GEAR);
                    if (recommendedGearIndex != -1) {
                        hike.setRecommendedGear(cursor.getString(recommendedGearIndex));
                    }

                    int imagePathIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_IMAGE_PATH);
                    if (imagePathIndex != -1) {
                        hike.setImagePath(cursor.getString(imagePathIndex));
                    }

                    hikes.add(hike);
                }
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        hikeAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes(searchView.getQuery().toString());
    }
}
