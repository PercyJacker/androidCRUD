package com.example.newcrud.param;

/**
 * Think of this like your .env / config.js.
 * Central place for DB name, table name, and column names.
 */
public class params {
    // Bump this when you change table structure (like a migration number)
    public static final int DB_VERSION = 1;

    // DB file name (SQLite stores it on the device)
    public static final String DB_NAME = "contact_db";

    // Single table for our demo
    public static final String TABLE_NAME = "contact_table";

    // Column names (must match your CREATE TABLE script)
    public static final String KEY_ID = "id";               // PRIMARY KEY
    public static final String KEY_NAME = "name";           // contact name
    public static final String KEY_PHONE = "phone_number";  // contact phone
}

