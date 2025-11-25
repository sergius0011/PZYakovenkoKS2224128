package com.example.pzyakovenkoks2224128;

import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "cityinfo.db";
    private static final int SCHEMA = 1;

    public static final String TABLE = "users";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_YEAR = "year";

    private final Context myContext;
    private String dbPath;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, SCHEMA);
        this.myContext = context;
        this.dbPath = context.getDatabasePath(DB_NAME).getPath();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    public void createDb() {
        if (!isDbExists()) {
            try {
                copyDatabaseFromAssets();
                Log.d("DatabaseHelper", "База данных скопирована из assets");
            } catch (IOException e) {
                Log.e("DatabaseHelper", "Ошибка копирования БД", e);
            }
        }
    }

    private boolean isDbExists() {
        return myContext.getDatabasePath(DB_NAME).exists();
    }

    private void copyDatabaseFromAssets() throws IOException {
        InputStream inputStream = myContext.getAssets().open(DB_NAME);
        FileOutputStream outputStream = new FileOutputStream(dbPath);

        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) > 0) {
            outputStream.write(buffer, 0, length);
        }

        outputStream.flush();
        outputStream.close();
        inputStream.close();
    }

    public SQLiteDatabase openReadable() throws SQLException {
        return SQLiteDatabase.openDatabase(dbPath, null, SQLiteDatabase.OPEN_READONLY);
    }

    public List<String> getAllNames() {
        List<String> names = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = openReadable();
            cursor = db.query(TABLE, new String[]{COLUMN_NAME}, null, null, null, null, COLUMN_ID + " ASC");
            while (cursor.moveToNext()) {
                names.add(cursor.getString(0));
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Ошибка чтения имён", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return names;
    }
}