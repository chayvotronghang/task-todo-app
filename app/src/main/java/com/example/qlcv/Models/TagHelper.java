package com.example.qlcv.Models;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class TagHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "task_manager.db";
    private static final int DATABASE_VERSION = 4; // PHẢI khớp với DatabaseHelper (version 4)

    // Bảng TAG
    public static final String TABLE_TAG = "tag";
    public static final String COL_TAG_ID = "tag_id";
    public static final String COL_TAG_NAME = "tag_name";
    public static final String COL_TAG_NOTES = "tag_notes";
    public static final String COL_TAG_COLOR = "tag_color";

    public TagHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng TAG với cột notes và color (chỉ tạo nếu chưa tồn tại)
        String CREATE_TAG_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_TAG + " (" +
                COL_TAG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TAG_NAME + " TEXT UNIQUE NOT NULL, " +
                COL_TAG_NOTES + " TEXT, " +
                COL_TAG_COLOR + " TEXT" +
                ")";
        db.execSQL(CREATE_TAG_TABLE);
        Log.d("TagHelper", "Tạo bảng TAG thành công");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Khi upgrade, thêm cột tag_color nếu chưa có
        try {
            // Kiểm tra xem cột tag_color đã tồn tại chưa
            Cursor cursor = db.rawQuery("PRAGMA table_info(" + TABLE_TAG + ")", null);
            boolean hasColorColumn = false;
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String columnName = cursor.getString(1); // Column name is at index 1
                    if (COL_TAG_COLOR.equals(columnName)) {
                        hasColorColumn = true;
                        break;
                    }
                }
                cursor.close();
            }
            
            // Nếu chưa có cột tag_color, thêm vào
            if (!hasColorColumn) {
                db.execSQL("ALTER TABLE " + TABLE_TAG + " ADD COLUMN " + COL_TAG_COLOR + " TEXT");
                Log.d("TagHelper", "Đã thêm cột tag_color vào bảng TAG");
            }
        } catch (Exception e) {
            Log.e("TagHelper", "Lỗi khi upgrade database", e);
        }
        Log.d("TagHelper", "Nâng cấp database TAG từ version " + oldVersion + " lên " + newVersion);
    }
    
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Không làm gì khi downgrade - chỉ đảm bảo bảng tồn tại
        onCreate(db);
        Log.d("TagHelper", "Downgrade database TAG từ version " + oldVersion + " xuống " + newVersion);
    }

    // ==================== TAG OPERATIONS ====================

    // Thêm tag mới (có notes và color)
    public long insertTag(String tagName, String notes, String color) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TAG_NAME, tagName);
        values.put(COL_TAG_NOTES, notes);
        values.put(COL_TAG_COLOR, color);
        return db.insert(TABLE_TAG, null, values);
    }

    // Thêm tag mới (có notes, không có color)
    public long insertTag(String tagName, String notes) {
        return insertTag(tagName, notes, null);
    }

    // Thêm tag mới (không có notes và color)
    public long insertTag(String tagName) {
        return insertTag(tagName, null, null);
    }

    // Đảm bảo bảng tag tồn tại (dùng khi database đã được tạo bởi DatabaseHelper)
    private void ensureTableExists(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{TABLE_TAG});
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        
        if (!exists) {
            onCreate(db);
        }
    }

    // Lấy tất cả tag
    public ArrayList<Tag_Item> getAllTags() {
        SQLiteDatabase db = this.getReadableDatabase();
        ensureTableExists(db);
        
        ArrayList<Tag_Item> tagList = new ArrayList<>();

        Cursor cursor = db.query(TABLE_TAG,
                null, // Lấy tất cả các cột
                null, null, null, null,
                COL_TAG_NAME + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Tag_Item tag = new Tag_Item();
                tag.setTag_id(cursor.getString(cursor.getColumnIndexOrThrow(COL_TAG_ID)));
                tag.setTag_name(cursor.getString(cursor.getColumnIndexOrThrow(COL_TAG_NAME)));
                tag.setTag_notes(cursor.getString(cursor.getColumnIndexOrThrow(COL_TAG_NOTES)));
                
                // Lấy tag_color (có thể null nếu cột chưa tồn tại trong database cũ)
                int colorIndex = cursor.getColumnIndex(COL_TAG_COLOR);
                if (colorIndex >= 0) {
                    tag.setTag_color(cursor.getString(colorIndex));
                }
                
                tagList.add(tag);
            } while (cursor.moveToNext());
            cursor.close();
        }

        return tagList;
    }

    // Thêm method này vào class TagHelper:
    public String getTagColorByName(String tagName) {
        SQLiteDatabase db = this.getReadableDatabase();
        ensureTableExists(db);

        String color = null;
        Cursor cursor = db.query(TABLE_TAG,
                new String[]{COL_TAG_COLOR},
                COL_TAG_NAME + " = ?",
                new String[]{tagName},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int colorIndex = cursor.getColumnIndex(COL_TAG_COLOR);
            if (colorIndex >= 0) {
                color = cursor.getString(colorIndex);
            }
            cursor.close();
        }

        return color;
    }
    public boolean isTagExists(String tagName) {
        SQLiteDatabase db = this.getReadableDatabase();
        ensureTableExists(db);

        Cursor cursor = db.query(TABLE_TAG,
                new String[]{COL_TAG_NAME},
                COL_TAG_NAME + " = ?",
                new String[]{tagName},
                null, null, null);

        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) {
            cursor.close();
        }

        return exists;
    }
    // Xóa tag
    public int deleteTag(String tagName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ensureTableExists(db);
        
        return db.delete(TABLE_TAG,
                COL_TAG_NAME + " = ?",
                new String[]{tagName});
    }
}