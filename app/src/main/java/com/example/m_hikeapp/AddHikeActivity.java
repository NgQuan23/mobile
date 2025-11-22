package com.example.m_hikeapp;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddHikeActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int PERMISSION_REQUEST_CAMERA = 2;
    private static final int PERMISSION_REQUEST_LOCATION = 3;
    private static final int REQUEST_PICK_IMAGE = 4;
    private static final int REQUEST_MAP_LOCATION = 5;
    private static final String TAG = "AddHikeActivity";

    private EditText hikeNameEditText;
    private EditText locationEditText;
    private Button getLocationButton;
    private TextView dateTextView;
    private RadioGroup parkingRadioGroup;
    private EditText lengthEditText;
    private Spinner difficultySpinner;
    private EditText descriptionEditText;
    private EditText trailConditionEditText;
    private EditText recommendedGearEditText;
    private Button addPhotoButton;
    private ImageView hikeImageView;
    private Button saveButton;

    private DatabaseHelper dbHelper;
    private long hikeId = -1;
    private String currentPhotoPath;
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_hike);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        hikeNameEditText = findViewById(R.id.hikeNameEditText);
        locationEditText = findViewById(R.id.locationEditText);
        getLocationButton = findViewById(R.id.getLocationButton);
        dateTextView = findViewById(R.id.dateTextView);
        parkingRadioGroup = findViewById(R.id.parkingRadioGroup);
        lengthEditText = findViewById(R.id.lengthEditText);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        trailConditionEditText = findViewById(R.id.trailConditionEditText);
        recommendedGearEditText = findViewById(R.id.recommendedGearEditText);
        addPhotoButton = findViewById(R.id.addPhotoButton);
        hikeImageView = findViewById(R.id.hikeImageView);
        saveButton = findViewById(R.id.saveButton);

        hikeId = getIntent().getLongExtra("hike_id", -1);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.difficulty_levels, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        difficultySpinner.setAdapter(adapter);

        if (hikeId != -1) {
            saveButton.setText(R.string.update);
            loadHikeDetails();
        }

        dateTextView.setOnClickListener(v -> showDatePickerDialog());
        getLocationButton.setOnClickListener(v -> showLocationChoiceDialog());
        addPhotoButton.setOnClickListener(v -> showPhotoChoiceDialog());
        saveButton.setOnClickListener(v -> saveHike());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.add_hike_scroll_view), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showLocationChoiceDialog() {
        final CharSequence[] options = {"Get Current Location", "Choose on Map", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Get Location");
        builder.setItems(options, (dialog, item) -> {
            if (options[item].equals("Get Current Location")) {
                getLocation();
            } else if (options[item].equals("Choose on Map")) {
                Intent intent = new Intent(AddHikeActivity.this, MapActivity.class);
                startActivityForResult(intent, REQUEST_MAP_LOCATION);
            } else if (options[item].equals("Cancel")) {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void showPhotoChoiceDialog() {
        final CharSequence[] options = {getString(R.string.take_photo), getString(R.string.choose_from_gallery), getString(R.string.cancel)};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.add_a_photo);
        builder.setItems(options, (dialog, item) -> {
            if (options[item].equals(getString(R.string.take_photo))) {
                takePhoto();
            } else if (options[item].equals(getString(R.string.choose_from_gallery))) {
                choosePhotoFromGallery();
            } else if (options[item].equals(getString(R.string.cancel))) {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void choosePhotoFromGallery() {
        Intent pickPhotoIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(pickPhotoIntent, REQUEST_PICK_IMAGE);
    }

    private void loadHikeDetails() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_HIKES,
                null, DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(hikeId)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            hikeNameEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)));
            locationEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOCATION)));
            dateTextView.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)));
            String parking = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PARKING));
            if (parking != null && parking.equals("Yes")) {
                ((RadioButton) findViewById(R.id.parkingYesRadioButton)).setChecked(true);
            } else {
                ((RadioButton) findViewById(R.id.parkingNoRadioButton)).setChecked(true);
            }
            lengthEditText.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LENGTH))));
            String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY));
            ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) difficultySpinner.getAdapter();
            int spinnerPosition = adapter.getPosition(difficulty);
            if (spinnerPosition >= 0) {
                difficultySpinner.setSelection(spinnerPosition);
            }
            descriptionEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)));
            trailConditionEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TRAIL_CONDITION)));
            recommendedGearEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RECOMMENDED_GEAR)));
            currentPhotoPath = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IMAGE_PATH));
            if (currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
                Glide.with(this).load(currentPhotoPath).into(hikeImageView);
            }
            cursor.close();
        }
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, year1, monthOfYear, dayOfMonth) ->
                dateTextView.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1), year, month, day).show();
    }

    private void getLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_LOCATION);
        } else {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(this, location -> {
                        if (location != null) {
                            locationEditText.setText(location.getLatitude() + ", " + location.getLongitude());
                        } else {
                            Toast.makeText(this, R.string.unable_to_get_location, Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void takePhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
        } else {
            dispatchTakePictureIntent();
        }
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Log.e(TAG, "Error creating image file", ex);
                Toast.makeText(this, R.string.error_creating_image_file, Toast.LENGTH_SHORT).show();
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.example.m_hikeapp.provider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dispatchTakePictureIntent();
            } else {
                Toast.makeText(this, R.string.camera_permission_required, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == PERMISSION_REQUEST_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocation();
            } else {
                Toast.makeText(this, R.string.location_permission_required, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                Glide.with(this).load(currentPhotoPath).into(hikeImageView);
            } else if (requestCode == REQUEST_PICK_IMAGE && data != null && data.getData() != null) {
                Uri selectedImageUri = data.getData();
                try {
                    currentPhotoPath = copyImageToAppStorage(selectedImageUri);
                    Glide.with(this).load(currentPhotoPath).into(hikeImageView);
                } catch (IOException e) {
                    Log.e(TAG, "Failed to copy image from gallery", e);
                    Toast.makeText(this, "Failed to load image from gallery", Toast.LENGTH_SHORT).show();
                }
            } else if (requestCode == REQUEST_MAP_LOCATION && data != null) {
                double latitude = data.getDoubleExtra("latitude", 0);
                double longitude = data.getDoubleExtra("longitude", 0);
                locationEditText.setText(latitude + ", " + longitude);
            }
        }
    }

    private String copyImageToAppStorage(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        File file = createImageFile(); // Reuse createImageFile to generate a unique file in our app's storage
        try (OutputStream outputStream = new FileOutputStream(file)) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = inputStream.read(buf)) > 0) {
                outputStream.write(buf, 0, len);
            }
        }
        inputStream.close();
        return file.getAbsolutePath();
    }

    private void saveHike() {
        try {
            String name = hikeNameEditText.getText().toString().trim();
            String location = locationEditText.getText().toString().trim();
            String date = dateTextView.getText().toString().trim();
            int selectedParkingId = parkingRadioGroup.getCheckedRadioButtonId();
            String lengthStr = lengthEditText.getText().toString().trim();
            String difficulty = "";
            if (difficultySpinner.getSelectedItem() != null) {
                difficulty = difficultySpinner.getSelectedItem().toString();
            }
            String description = descriptionEditText.getText().toString().trim();
            String trailCondition = trailConditionEditText.getText().toString().trim();
            String recommendedGear = recommendedGearEditText.getText().toString().trim();

            if (name.isEmpty() || location.isEmpty() || date.equals(getString(R.string.select_date)) || selectedParkingId == -1 || lengthStr.isEmpty() || difficulty.isEmpty()) {
                Toast.makeText(this, R.string.please_fill_in_all_required_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            double length;
            try {
                length = Double.parseDouble(lengthStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.please_enter_a_valid_number_for_the_length, Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_NAME, name);
            values.put(DatabaseHelper.COLUMN_LOCATION, location);
            values.put(DatabaseHelper.COLUMN_DATE, date);
            values.put(DatabaseHelper.COLUMN_PARKING, ((RadioButton) findViewById(selectedParkingId)).getText().toString());
            values.put(DatabaseHelper.COLUMN_LENGTH, length);
            values.put(DatabaseHelper.COLUMN_DIFFICULTY, difficulty);
            values.put(DatabaseHelper.COLUMN_DESCRIPTION, description);
            values.put(DatabaseHelper.COLUMN_TRAIL_CONDITION, trailCondition);
            values.put(DatabaseHelper.COLUMN_RECOMMENDED_GEAR, recommendedGear);
            values.put(DatabaseHelper.COLUMN_IMAGE_PATH, currentPhotoPath);

            if (hikeId == -1) {
                long newRowId = db.insert(DatabaseHelper.TABLE_HIKES, null, values);
                if (newRowId != -1) {
                    Toast.makeText(this, R.string.hike_saved_successfully, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, R.string.error_saving_hike, Toast.LENGTH_SHORT).show();
                }
            } else {
                int rowsAffected = db.update(DatabaseHelper.TABLE_HIKES, values, DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(hikeId)});
                if (rowsAffected > 0) {
                    Toast.makeText(this, R.string.hike_updated_successfully, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, R.string.error_updating_hike, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving hike", e);
            Toast.makeText(this, R.string.an_unexpected_error_occurred_while_saving_the_hike, Toast.LENGTH_LONG).show();
        }
    }
}
