package com.grampus.hualauncherkai.db;

import static com.grampus.hualauncherkai.db.PendingRequestDbHelper.COL_ACTION;
import static com.grampus.hualauncherkai.db.PendingRequestDbHelper.COL_ID;
import static com.grampus.hualauncherkai.db.PendingRequestDbHelper.COL_PARAMS;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.core.util.Pair;

import com.grampus.hualauncherkai.util.ToastUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * @author fsy
 * @date 2025/2/19 14:14
 * @description
 */
public class RequestRepository {
    private final PendingRequestDbHelper dbHelper;

    public RequestRepository(Context context) {
        dbHelper = new PendingRequestDbHelper(context);
    }

    // 保存请求到数据库
    public void saveRequest(String action, String params) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ACTION, action);
        values.put(COL_PARAMS, params);
        db.insert(PendingRequestDbHelper.TABLE_REQUESTS, null, values);
        db.close();
    }

    /*/ 获取所有待处理请求
    public List<Pair<String, String>> getAllRequests() {
        List<Pair<String, String>> requests = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                PendingRequestDbHelper.TABLE_REQUESTS,
                new String[]{COL_ID, COL_ACTION, COL_PARAMS},
                null, null, null, null, null
        );

        while (cursor.moveToNext()) {
            long id = cursor.getLong(0);
            String action = cursor.getString(0);
            String params = cursor.getString(1);
            requests.add(new Pair<>(action, params));
        }
        cursor.close();
        db.close();
        return requests;
    }
*/
    public List<Pair<Long, String>> getAllRequests() {
        List<Pair<Long, String>> requests = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                PendingRequestDbHelper.TABLE_REQUESTS,
                new String[]{COL_ID, COL_ACTION, COL_PARAMS},
                null, null, null, null, null
        )) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(0);
                String action = cursor.getString(1);
                String params = cursor.getString(2);

                // 建议保留原始数据（不要拼接）
                String rawData = action + params;
                requests.add(new Pair<>(id, rawData));
            }
        } catch (Exception e) {
            ToastUtil.errlog("D--Query error" + e);
        } finally {
            db.close();
        }
        return requests;
    }

    // 删除已完成的请求
    public void deleteRequest(String action, String params) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(PendingRequestDbHelper.TABLE_REQUESTS,
                COL_ACTION + "=? AND " + COL_PARAMS + "=?",
                new String[]{action, params});
        db.close();
    }
    public void deleteRequestById(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(PendingRequestDbHelper.TABLE_REQUESTS,COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}

