package com.example.newcrud.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.newcrud.model.contact;
import com.example.newcrud.param.params;

import java.util.ArrayList;
import java.util.List;

/**
 * Think of this like a minimal ORM/repository.
 * - onCreate(): first migration, runs CREATE TABLE
 * - onUpgrade(): destructive migration (drops & recreates)
 * - addContact / getAllContacts / updateContact / deleteContact: CRUD ops
 */
public class DbHandler extends SQLiteOpenHelper {

    // "Open a connection" to the app's SQLite DB (Android manages the file)
    public DbHandler(Context context) {
        super(context, params.DB_NAME, null, params.DB_VERSION);
    }

    // First time DB is accessed → create tables (like running an initial migration)
    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE " + params.TABLE_NAME + " (" +
                params.KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + // PK
                params.KEY_NAME + " TEXT NOT NULL, " +                    // name
                params.KEY_PHONE + " TEXT NOT NULL" +                     // phone
                ")";
        db.execSQL(create);
    }

    // If DB version increases → drop & recreate (simple dev flow)
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + params.TABLE_NAME);
        onCreate(db);
    }

    // CREATE (POST /contacts)
    public void addContact(contact c) {
        SQLiteDatabase db = this.getWritableDatabase(); // write-mode
        try {
            // Like an INSERT payload/body
            ContentValues values = new ContentValues();
            values.put(params.KEY_NAME, c.getName());
            values.put(params.KEY_PHONE, c.getPhoneNumber());
            db.insert(params.TABLE_NAME, null, values); // INSERT INTO ...
        } finally {
            db.close(); // always close
        }
    }

    // READ ALL (GET /contacts)
    public List<contact> getAllContacts() {
        List<contact> contacts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase(); // read-mode
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT * FROM " + params.TABLE_NAME + " ORDER BY " + params.KEY_ID + " DESC",
                    null
            );
            // Map each row -> contact object (like mapping rows to JSON)
            if (cursor.moveToFirst()) {
                do {
                    contact c = new contact();
                    c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(params.KEY_ID)));
                    c.setName(cursor.getString(cursor.getColumnIndexOrThrow(params.KEY_NAME)));
                    c.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(params.KEY_PHONE)));
                    contacts.add(c);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return contacts;
    }

    // UPDATE (PUT /contacts/:id)
    public int updateContact(contact c) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(params.KEY_NAME, c.getName());
            values.put(params.KEY_PHONE, c.getPhoneNumber());
            // WHERE id = ?
            return db.update(params.TABLE_NAME, values, params.KEY_ID + "=?",
                    new String[]{String.valueOf(c.getId())});
        } finally {
            db.close();
        }
    }

    // DELETE (DELETE /contacts/:id)
    public int deleteContact(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            return db.delete(params.TABLE_NAME, params.KEY_ID + "=?",
                    new String[]{String.valueOf(id)});
        } finally {
            db.close();
        }
    }

    // Dev helper: wipe all rows (like TRUNCATE)
    public void clearAll() {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(params.TABLE_NAME, null, null);
        } finally {
            db.close();
        }
    }
}