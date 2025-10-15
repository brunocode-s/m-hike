package com.example.mhike.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mhike.models.Observation;

import java.util.ArrayList;
import java.util.List;

public class ObservationDao {
    private DBHelper dbHelper;

    public ObservationDao(Context ctx) {
        dbHelper = new DBHelper(ctx.getApplicationContext());
    }

    public long insert(Observation o) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("hike_id", o.hikeId);
        cv.put("observation", o.observationText);
        cv.put("observed_at", o.observedAtIso);
        cv.put("comments", o.comments);
        long id = db.insert("observations", null, cv);
        db.close();
        return id;
    }

    public int update(Observation o) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("observation", o.observationText);
        cv.put("observed_at", o.observedAtIso);
        cv.put("comments", o.comments);
        int rows = db.update("observations", cv, "id = ?", new String[]{ String.valueOf(o.id) });
        db.close();
        return rows;
    }

    public int delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("observations", "id = ?", new String[]{ String.valueOf(id) });
        db.close();
        return rows;
    }

    public List<Observation> getByHikeId(long hikeId) {
        List<Observation> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM observations WHERE hike_id = ? ORDER BY observed_at DESC", new String[]{ String.valueOf(hikeId) });
        while (c.moveToNext()) {
            Observation o = new Observation();
            o.id = c.getLong(c.getColumnIndexOrThrow("id"));
            o.hikeId = c.getLong(c.getColumnIndexOrThrow("hike_id"));
            o.observationText = c.getString(c.getColumnIndexOrThrow("observation"));
            o.observedAtIso = c.getString(c.getColumnIndexOrThrow("observed_at"));
            o.comments = c.getString(c.getColumnIndexOrThrow("comments"));
            list.add(o);
        }
        c.close();
        db.close();
        return list;
    }

    public Observation getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM observations WHERE id = ?", new String[]{ String.valueOf(id) });
        if (c.moveToFirst()) {
            Observation o = new Observation();
            o.id = c.getLong(c.getColumnIndexOrThrow("id"));
            o.hikeId = c.getLong(c.getColumnIndexOrThrow("hike_id"));
            o.observationText = c.getString(c.getColumnIndexOrThrow("observation"));
            o.observedAtIso = c.getString(c.getColumnIndexOrThrow("observed_at"));
            o.comments = c.getString(c.getColumnIndexOrThrow("comments"));
            c.close();
            db.close();
            return o;
        } else {
            c.close();
            db.close();
            return null;
        }
    }
}
