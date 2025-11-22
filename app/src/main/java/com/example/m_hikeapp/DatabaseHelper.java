package com.example.m_hikeapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "MHike.db";
    public static final int DATABASE_VERSION = 5; // Incremented version

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";

    // Hikes table
    public static final String TABLE_HIKES = "hikes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PARKING = "parking";
    public static final String COLUMN_LENGTH = "length";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_TRAIL_CONDITION = "trail_condition";
    public static final String COLUMN_RECOMMENDED_GEAR = "recommended_gear";
    public static final String COLUMN_IMAGE_PATH = "image_path";

    // Observations table
    public static final String TABLE_OBSERVATIONS = "observations";
    public static final String COLUMN_OBSERVATION_ID = "_id";
    public static final String COLUMN_OBSERVATION = "observation";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_COMMENTS = "comments";
    public static final String COLUMN_HIKE_ID = "hike_id";

    private static final String TABLE_USERS_CREATE =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USERNAME + " TEXT UNIQUE NOT NULL, " +
                    COLUMN_PASSWORD + " TEXT NOT NULL" +
                    ");";

    private static final String TABLE_HIKES_CREATE =
            "CREATE TABLE " + TABLE_HIKES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_LOCATION + " TEXT NOT NULL, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_PARKING + " TEXT NOT NULL, " +
                    COLUMN_LENGTH + " REAL NOT NULL, " +
                    COLUMN_DIFFICULTY + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_TRAIL_CONDITION + " TEXT, " +
                    COLUMN_RECOMMENDED_GEAR + " TEXT, " +
                    COLUMN_IMAGE_PATH + " TEXT" +
                    ");";

    private static final String TABLE_OBSERVATIONS_CREATE =
            "CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                    COLUMN_OBSERVATION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_OBSERVATION + " TEXT NOT NULL, " +
                    COLUMN_TIME + " TEXT NOT NULL, " +
                    COLUMN_COMMENTS + " TEXT, " +
                    COLUMN_HIKE_ID + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COLUMN_HIKE_ID + ") REFERENCES " + TABLE_HIKES + "(" + COLUMN_ID + ")" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_USERS_CREATE);
        db.execSQL(TABLE_HIKES_CREATE);
        db.execSQL(TABLE_OBSERVATIONS_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        onCreate(db);
    }
}
