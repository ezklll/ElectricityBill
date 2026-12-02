package com.example.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "bills.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "month_index INTEGER, month TEXT, units INTEGER, rebate INTEGER, "
                + "total REAL, final_cost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    private ContentValues toValues(Bill b) {
        ContentValues v = new ContentValues();
        v.put("month_index", b.monthIndex);
        v.put("month", b.month);
        v.put("units", b.units);
        v.put("rebate", b.rebate);
        v.put("total", b.total);
        v.put("final_cost", b.finalCost);
        return v;
    }

    boolean insert(Bill b) {
        return getWritableDatabase().insert("bills", null, toValues(b)) != -1;
    }

    boolean update(Bill b) {
        return getWritableDatabase().update("bills", toValues(b), "id=?",
                new String[]{String.valueOf(b.id)}) > 0;
    }

    void delete(int id) {
        getWritableDatabase().delete("bills", "id=?", new String[]{String.valueOf(id)});
    }

    ArrayList<Bill> getAll() {
        ArrayList<Bill> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM bills ORDER BY month_index, id", null);
        while (c.moveToNext()) list.add(read(c));
        c.close();
        return list;
    }

    Bill get(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM bills WHERE id=?", new String[]{String.valueOf(id)});
        Bill b = c.moveToFirst() ? read(c) : null;
        c.close();
        return b;
    }

    private Bill read(Cursor c) {
        Bill b = new Bill();
        b.id = c.getInt(0);
        b.monthIndex = c.getInt(1);
        b.month = c.getString(2);
        b.units = c.getInt(3);
        b.rebate = c.getInt(4);
        b.total = c.getDouble(5);
        b.finalCost = c.getDouble(6);
        return b;
    }
}