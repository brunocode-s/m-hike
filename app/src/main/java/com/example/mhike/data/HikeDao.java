package com.example.mhike.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mhike.models.Hike;

import java.util.ArrayList;
import java.util.List;

public class HikeDao {
    private DBHelper dbHelper;

    public HikeDao(Context ctx) {
        dbHelper = new DBHelper(ctx.getApplicationContext());
    }

    public long insert(Hike h) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", h.name);
        cv.put("location", h.location);
        cv.put("date", h.dateIso);
        cv.put("parking", h.parking);
        cv.put("length", h.length);
        cv.put("difficulty", h.difficulty);
        cv.put("description", h.description);
        cv.put("terrain", h.terrain);
        cv.put("estimated_time", h.estimatedTime);
        long id = db.insert("hikes", null, cv);
        db.close();
        return id;
    }

    public int update(Hike h) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", h.name);
        cv.put("location", h.location);
        cv.put("date", h.dateIso);
        cv.put("parking", h.parking);
        cv.put("length", h.length);
        cv.put("difficulty", h.difficulty);
        cv.put("description", h.description);
        cv.put("terrain", h.terrain);
        cv.put("estimated_time", h.estimatedTime);
        int rows = db.update("hikes", cv, "id = ?", new String[]{ String.valueOf(h.id) });
        db.close();
        return rows;
    }

    public int delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("hikes", "id = ?", new String[]{ String.valueOf(id) });
        db.close();
        return rows;
    }

    public List<Hike> getAll() {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM hikes ORDER BY date ASC", null);
        while (c.moveToNext()) {
            Hike h = cursorToHike(c);
            list.add(h);
        }
        c.close();
        db.close();
        return list;
    }

    public Hike getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM hikes WHERE id = ?", new String[]{ String.valueOf(id) });
        if (c.moveToFirst()) {
            Hike h = cursorToHike(c);
            c.close();
            db.close();
            return h;
        } else {
            c.close();
            db.close();
            return null;
        }
    }

    public List<Hike> searchByNamePrefix(String prefix) {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM hikes WHERE name LIKE ? ORDER BY name ASC", new String[]{ prefix + "%" });
        while (c.moveToNext()) {
            list.add(cursorToHike(c));
        }
        c.close();
        db.close();
        return list;
    }

    public void resetDatabase() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("DELETE FROM observations");
        db.execSQL("DELETE FROM hikes");
        db.close();
    }

    private Hike cursorToHike(Cursor c) {
        Hike h = new Hike();
        h.id = c.getLong(c.getColumnIndexOrThrow("id"));
        h.name = c.getString(c.getColumnIndexOrThrow("name"));
        h.location = c.getString(c.getColumnIndexOrThrow("location"));
        h.dateIso = c.getString(c.getColumnIndexOrThrow("date"));
        h.parking = c.getString(c.getColumnIndexOrThrow("parking"));
        h.length = c.getDouble(c.getColumnIndexOrThrow("length"));
        h.difficulty = c.getString(c.getColumnIndexOrThrow("difficulty"));
        h.description = c.getString(c.getColumnIndexOrThrow("description"));
        h.terrain = c.getString(c.getColumnIndexOrThrow("terrain"));
        h.estimatedTime = c.getString(c.getColumnIndexOrThrow("estimated_time"));
        h.createdAtIso = c.getString(c.getColumnIndexOrThrow("created_at"));
        return h;
    }
}
