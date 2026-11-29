package com.huangyc.chroniccare;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DB = "chronic.db";
    public DbHelper(Context c) { super(c, DB, null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE records (id INTEGER PRIMARY KEY AUTOINCREMENT, ts INTEGER, type TEXT, date TEXT, time TEXT, v1 REAL, v2 REAL, v3 REAL, extra TEXT, note TEXT)");
        db.execSQL("CREATE TABLE settings (key TEXT PRIMARY KEY, value REAL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int old, int nw) {}

    public void insert(Record r) {
        getWritableDatabase().execSQL("INSERT INTO records (ts,type,date,time,v1,v2,v3,extra,note) VALUES (?,?,?,?,?,?,?,?,?)",
                new Object[]{r.ts, r.type, r.date, r.time, r.v1, r.v2, r.v3, r.extra, r.note});
    }
    public void delete(int id) {
        getWritableDatabase().delete("records", "id=?", new String[]{String.valueOf(id)});
    }
    public void clear() {
        getWritableDatabase().execSQL("DELETE FROM records");
    }
    public List<Record> all() {
        List<Record> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM records ORDER BY ts DESC", null);
        while (c.moveToNext()) list.add(from(c));
        c.close();
        return list;
    }
    public List<Record> byType(String type, int limit) {
        List<Record> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM records WHERE type=? ORDER BY ts ASC", new String[]{type});
        while (c.moveToNext()) list.add(from(c));
        c.close();
        if (list.size() > limit) list = list.subList(list.size() - limit, list.size());
        return list;
    }
    public Record latest(String type) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM records WHERE type=? ORDER BY ts DESC LIMIT 1", new String[]{type});
        Record r = null;
        if (c.moveToFirst()) r = from(c);
        c.close();
        return r;
    }
    public double setting(String key, double def) {
        Cursor c = getReadableDatabase().rawQuery("SELECT value FROM settings WHERE key=?", new String[]{key});
        double v = def;
        if (c.moveToFirst()) v = c.getDouble(0);
        c.close();
        return v;
    }
    public void setSetting(String key, double value) {
        getWritableDatabase().execSQL("INSERT OR REPLACE INTO settings (key,value) VALUES (?,?)", new Object[]{key, value});
    }
    private Record from(Cursor c) {
        Record r = new Record();
        r.id = c.getInt(c.getColumnIndex("id"));
        r.ts = c.getLong(c.getColumnIndex("ts"));
        r.type = c.getString(c.getColumnIndex("type"));
        r.date = c.getString(c.getColumnIndex("date"));
        r.time = c.getString(c.getColumnIndex("time"));
        r.v1 = c.getDouble(c.getColumnIndex("v1"));
        r.v2 = c.getDouble(c.getColumnIndex("v2"));
        r.v3 = c.getDouble(c.getColumnIndex("v3"));
        r.extra = c.getString(c.getColumnIndex("extra"));
        r.note = c.getString(c.getColumnIndex("note"));
        return r;
    }
    public static class Record {
        public int id;
        public long ts;
        public String type, date, time, extra, note;
        public double v1, v2, v3;
    }
}
