package com.grampus.hualauncherkai.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * @author fsy
 * @date 2025/2/19 14:09
 * @description
 */
// SQLiteOpenHelper子类
public class PendingRequestDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "pending_requests.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_REQUESTS = "requests";
    public static final String COL_ID = "_id";
    public static final String COL_ACTION = "action";
    public static final String COL_PARAMS = "params";

    public PendingRequestDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_REQUESTS + "(" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_ACTION + " TEXT," +
                COL_PARAMS + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REQUESTS);
        onCreate(db);
    }
}


