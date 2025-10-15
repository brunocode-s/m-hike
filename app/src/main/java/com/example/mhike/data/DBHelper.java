package com.example.mhike.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "mhike.db";
    private static final int DB_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.execSQL("PRAGMA foreign_keys = ON;");
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createHikes = "CREATE TABLE hikes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "location TEXT NOT NULL," +
                "date TEXT NOT NULL," +
                "parking TEXT NOT NULL," +
                "length REAL NOT NULL," +
                "difficulty TEXT NOT NULL," +
                "description TEXT," +
                "terrain TEXT," +
                "estimated_time TEXT," +
                "created_at TEXT DEFAULT (datetime('now'))" +
                ");";

        String createObservations = "CREATE TABLE observations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "hike_id INTEGER NOT NULL," +
                "observation TEXT NOT NULL," +
                "observed_at TEXT NOT NULL," +
                "comments TEXT," +
                "FOREIGN KEY(hike_id) REFERENCES hikes(id) ON DELETE CASCADE" +
                ");";

        db.execSQL(createHikes);
        db.execSQL(createObservations);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS observations");
        db.execSQL("DROP TABLE IF EXISTS hikes");
        onCreate(db);
    }
}
