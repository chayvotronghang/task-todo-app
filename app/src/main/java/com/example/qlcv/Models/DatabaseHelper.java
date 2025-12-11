package com.example.qlcv.Models;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Thông tin database
    private static final String DATABASE_NAME = "task_manager.db";
    private static final int DATABASE_VERSION = 4;

    // Tên bảng
    public static final String TABLE_TASK = "task";

    // Cột bảng TASK
    public static final String COL_TASK_ID = "task_id";
    public static final String COL_TASK_USER_EMAIL = "user_email";
    public static final String COL_TASK_START = "task_start";
    public static final String COL_TASK_END = "task_end";
    public static final String COL_TASK_TITLE = "task_title";
    public static final String COL_TASK_NOTE = "task_note";
    public static final String COL_TYPE_NOTIFICATION = "type_notification";
    public static final String COL_RECURRING_DAYS = "recurring_days";
    public static final String COL_DATE = "date";
    public static final String COL_IS_CHECK = "is_check";
    public static final String COL_TAG = "tag"; // Thêm cột tag mới

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TASK_TABLE = "CREATE TABLE " + TABLE_TASK + " (" +
                COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TASK_USER_EMAIL + " TEXT, " +
                COL_TASK_START + " TEXT NOT NULL, " +
                COL_TASK_END + " TEXT NOT NULL, " +
                COL_TASK_TITLE + " TEXT, " +
                COL_TASK_NOTE + " TEXT, " +
                COL_TYPE_NOTIFICATION + " TEXT NOT NULL, " +
                COL_RECURRING_DAYS + " TEXT, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_IS_CHECK + " INTEGER NOT NULL DEFAULT 0, " +
                COL_TAG + " TEXT" + // Thêm cột tag
                ")";

        db.execSQL(CREATE_TASK_TABLE);
        Log.d("DatabaseHelper", "Tạo bảng TASK thành công");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASK);
        onCreate(db);
        Log.d("DatabaseHelper", "Database upgraded from " + oldVersion + " -> " + newVersion);
    }

    // ==================== INSERT OPERATIONS ====================

    // Thêm task mới - Tự động tạo bản sao nếu là task lặp lại
    // Giới hạn 90 ngày để tránh tạo quá nhiều record
    public long insertTask(Task task) {
        if (task.getRecurringDays() != null &&
                !task.getRecurringDays().equals("Không lặp") &&
                !task.getRecurringDays().isEmpty()) {

            LocalDate endDate = task.getDate().plusDays(90);
            int created = insertTaskWithRepeat(task, endDate);
            return created > 0 ? 1 : -1;
        }

        return insertTaskSingle(task);
    }

    // Insert task và tự động tạo các bản sao cho task lặp lại
    public int insertTaskWithRepeat(Task task, LocalDate repeatUntilDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        int totalInserted = 0;

        try {
            db.beginTransaction();

            // 1. Insert task gốc
            long result = insertTaskSingle(task);
            if (result == -1) {
                Log.e("DatabaseHelper", "Lỗi insert task gốc");
                return 0;
            }
            totalInserted++;

            // 2. Nếu không lặp lại → Dừng
            String repeatMode = task.getRecurringDays();
            if (repeatMode == null || repeatMode.isEmpty() || repeatMode.equals("Không lặp")) {
                db.setTransactionSuccessful();
                return totalInserted;
            }

            // 3. Tính ngày kết thúc lặp
            LocalDate endDate = repeatUntilDate != null ? repeatUntilDate : task.getDate().plusDays(90);

            // 4. Tạo các bản sao theo chế độ lặp - GIỮ NGUYÊN recurringDays
            ArrayList<LocalDate> repeatDates = calculateRepeatDates(task.getDate(), endDate, repeatMode);

            for (LocalDate repeatDate : repeatDates) {
                Task repeatTask = cloneTask(task);
                repeatTask.setDate(repeatDate);
                // GIỮ NGUYÊN recurringDays từ task gốc (KHÔNG set thành "Không lặp")

                long insertResult = insertTaskSingle(repeatTask);
                if (insertResult != -1) {
                    totalInserted++;
                }
            }

            db.setTransactionSuccessful();
            Log.d("DatabaseHelper", "Tạo " + totalInserted + " tasks (1 gốc + " + (totalInserted-1) + " bản sao)");

        } catch (Exception e) {
            Log.e("DatabaseHelper", "Lỗi insertTaskWithRepeat", e);
        } finally {
            db.endTransaction();
        }

        return totalInserted;
    }

    // Insert 1 task đơn (không tạo bản sao)
    private long insertTaskSingle(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_USER_EMAIL, task.getUserEmail());
        values.put(COL_TASK_START, task.getTaskStart());
        values.put(COL_TASK_END, task.getTaskEnd());
        values.put(COL_TASK_TITLE, task.getTaskTitle());
        values.put(COL_TASK_NOTE, task.getTaskNote());
        values.put(COL_TYPE_NOTIFICATION, task.getTypeNotification());
        values.put(COL_RECURRING_DAYS, task.getRecurringDays());
        values.put(COL_IS_CHECK, task.isCheck() ? 1 : 0);
        values.put(COL_TAG, task.getTag()); // Thêm tag

        LocalDate date = task.getDate();
        if (date == null) {
            date = LocalDate.now();
        }
        values.put(COL_DATE, date.toString());

        return db.insert(TABLE_TASK, null, values);
    }

    // ==================== READ OPERATIONS ====================

    // Lấy tất cả task
    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TASK, null,
                null, null, null, null, COL_TASK_START + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = extractTaskFromCursor(cursor);
                taskList.add(task);
            } while (cursor.moveToNext());

            cursor.close();
        }

        Log.d("DatabaseHelper", "Lấy " + taskList.size() + " tasks");
        return taskList;
    }

    // Lấy task theo ID
    public Task getTaskById(int taskId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASK, null,
                COL_TASK_ID + " = ?", new String[]{String.valueOf(taskId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Task task = extractTaskFromCursor(cursor);
            cursor.close();
            return task;
        }

        if (cursor != null) cursor.close();
        return null;
    }

    // Lấy task theo ngày cụ thể
    public ArrayList<Task> getTasksByDate(LocalDate date) {
        ArrayList<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            String dateString = date.toString();

            cursor = db.query(TABLE_TASK, null,
                    COL_DATE + " = ?", new String[]{dateString},
                    null, null, COL_TASK_START + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Task task = extractTaskFromCursor(cursor);
                    taskList.add(task);
                } while (cursor.moveToNext());
            }

            Log.d("DatabaseHelper", "Lấy " + taskList.size() + " tasks cho ngày " + dateString);

        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getTasksByDate: " + e.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }

        }

        return taskList;
    }


    // Lấy task theo tag
    public ArrayList<Task> getTasksByTag(String tag) {
        ArrayList<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TASK, null,
                COL_TAG + " = ?", new String[]{tag},
                null, null, COL_TASK_START + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = extractTaskFromCursor(cursor);
                taskList.add(task);
            } while (cursor.moveToNext());

            cursor.close();
        }

        Log.d("DatabaseHelper", "Lấy " + taskList.size() + " tasks với tag: " + tag);
        return taskList;
    }

    // Lấy danh sách tất cả các tag đang có
    public ArrayList<String> getAllTags() {
        ArrayList<String> tagList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(true, TABLE_TASK,
                new String[]{COL_TAG},
                COL_TAG + " IS NOT NULL AND " + COL_TAG + " != ''",
                null, null, null, COL_TAG + " ASC", null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String tag = cursor.getString(cursor.getColumnIndexOrThrow(COL_TAG));
                tagList.add(tag);
            } while (cursor.moveToNext());
            cursor.close();
        }

        Log.d("DatabaseHelper", "Lấy " + tagList.size() + " tags");
        return tagList;
    }




    // ==================== UPDATE OPERATIONS ====================

    // Cập nhật task thông thường
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_USER_EMAIL, task.getUserEmail());
        values.put(COL_TASK_START, task.getTaskStart());
        values.put(COL_TASK_END, task.getTaskEnd());
        values.put(COL_TASK_TITLE, task.getTaskTitle());
        values.put(COL_TASK_NOTE, task.getTaskNote());
        values.put(COL_TYPE_NOTIFICATION, task.getTypeNotification());
        values.put(COL_RECURRING_DAYS, task.getRecurringDays());
        values.put(COL_DATE, task.getDate().toString());
        values.put(COL_IS_CHECK, task.isCheck() ? 1 : 0);
        values.put(COL_TAG, task.getTag()); // Thêm tag

        return db.update(TABLE_TASK, values,
                COL_TASK_ID + " = ?", new String[]{String.valueOf(task.getTaskId())});
    }

    // Cập nhật TẤT CẢ task thuộc cùng một chuỗi lặp
    public int updateAllRecurringTasks(Task originalTask, Task updatedTask) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            db.beginTransaction();

            // 1. XÓA toàn bộ task thuộc chuỗi cũ
            String where = COL_TASK_TITLE + " = ? AND " +
                    COL_TASK_START + " = ? AND " +
                    COL_TASK_END + " = ? AND " +
                    COL_RECURRING_DAYS + " = ?";

            String[] args = new String[]{
                    originalTask.getTaskTitle(),
                    originalTask.getTaskStart(),
                    originalTask.getTaskEnd(),
                    originalTask.getRecurringDays()
            };

            int deleted = db.delete(TABLE_TASK, where, args);
            Log.d("DatabaseHelper", "updateAllRecurringTasks - Đã xóa " + deleted + " task trong chuỗi cũ");

            // 2. TẠO LẠI chuỗi mới dựa trên updatedTask
            int totalInserted = 0;

            // Nếu không lặp → chỉ insert 1 task
            String repeatMode = updatedTask.getRecurringDays();
            if (repeatMode == null ||
                    repeatMode.isEmpty() ||
                    repeatMode.equals("Không lặp")) {

                long id = insertTaskSingle(updatedTask);
                if (id != -1) {
                    updatedTask.setTaskId((int) id);
                    totalInserted = 1;
                }

            } else {
                // Có lặp → dùng cơ chế insertTaskWithRepeat sẵn có
                LocalDate endDate = updatedTask.getDate() != null
                        ? updatedTask.getDate().plusDays(90)
                        : LocalDate.now().plusDays(90);

                totalInserted = insertTaskWithRepeat(updatedTask, endDate);
            }

            db.setTransactionSuccessful();

            Log.d("DatabaseHelper", "updateAllRecurringTasks - Đã tạo mới " + totalInserted + " task cho chuỗi mới");
            return totalInserted;

        } catch (Exception e) {
            Log.e("DatabaseHelper", "Lỗi updateAllRecurringTasks", e);
            return 0;
        } finally {
            db.endTransaction();
        }
    }

    // Cập nhật trạng thái hoàn thành của task
    public int updateTaskCheckStatus(int taskId, boolean isCheck) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_CHECK, isCheck ? 1 : 0);

        int result = db.update(TABLE_TASK, values,
                COL_TASK_ID + " = ?", new String[]{String.valueOf(taskId)});

        Log.d("DatabaseHelper", "Update check status của task " + taskId + " thành " + isCheck);
        return result;
    }
    public int updateTaskWithRepeatChange(Task oldTask, Task newTask) {
        SQLiteDatabase db = this.getWritableDatabase();

        String oldRepeat = oldTask.getRecurringDays();
        String newRepeat = newTask.getRecurringDays();

        boolean wasRepeating = oldRepeat != null &&
                !oldRepeat.isEmpty() &&
                !oldRepeat.equals("Không lặp");
        boolean isNowRepeating = newRepeat != null &&
                !newRepeat.isEmpty() &&
                !newRepeat.equals("Không lặp");

        // TRƯỜNG HỢP 1: Không lặp → Không lặp (update bình thường)
        if (!wasRepeating && !isNowRepeating) {
            return updateTask(newTask);
        }

        // TRƯỜNG HỢP 2: Có lặp → Có lặp (xóa cũ, tạo mới)
        if (wasRepeating && isNowRepeating) {
            return updateAllRecurringTasks(oldTask, newTask);
        }

        // TRƯỜNG HỢP 3: Không lặp → Có lặp (XÓA task cũ, TẠO chuỗi mới)
        if (!wasRepeating && isNowRepeating) {
            // Xóa task cũ
            db.delete(TABLE_TASK, COL_TASK_ID + " = ?",
                    new String[]{String.valueOf(oldTask.getTaskId())});

            // Tạo chuỗi mới
            LocalDate endDate = newTask.getDate().plusDays(90);
            int created = insertTaskWithRepeat(newTask, endDate);

            Log.d("DatabaseHelper", "Chuyển từ 'Không lặp' → 'Lặp': Đã tạo " + created + " tasks");
            return created;
        }

        // TRƯỜNG HỢP 4: Có lặp → Không lặp (XÓA toàn bộ chuỗi, TẠO 1 task mới)
        if (wasRepeating && !isNowRepeating) {
            // Xóa toàn bộ chuỗi cũ
            String where = COL_TASK_TITLE + " = ? AND " +
                    COL_TASK_START + " = ? AND " +
                    COL_TASK_END + " = ? AND " +
                    COL_RECURRING_DAYS + " = ?";

            String[] args = new String[]{
                    oldTask.getTaskTitle(),
                    oldTask.getTaskStart(),
                    oldTask.getTaskEnd(),
                    oldTask.getRecurringDays()
            };

            int deleted = db.delete(TABLE_TASK, where, args);

            // Tạo 1 task mới (không lặp)
            long newId = insertTaskSingle(newTask);

            Log.d("DatabaseHelper", "Chuyển từ 'Lặp' → 'Không lặp': Đã xóa " + deleted + " tasks, tạo 1 task mới");
            return (newId != -1) ? 1 : 0;
        }

        return 0;
    }

    // ==================== DELETE OPERATIONS ====================

    // Xóa task theo ID (chỉ xóa task đó, KHÔNG xóa bản sao)
    public int deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_TASK, COL_TASK_ID + " = ?",
                new String[]{String.valueOf(taskId)});
        Log.d("DatabaseHelper", "Đã xóa task ID: " + taskId);
        return result;
    }

    // Xóa task GỐC và TẤT CẢ bản sao của nó
    public int deleteTaskWithCopies(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            db.beginTransaction();

            // 1. Lấy thông tin task gốc
            Task originalTask = getTaskById(taskId);
            if (originalTask == null) {
                Log.e("DatabaseHelper", "Task " + taskId + " không tồn tại");
                return 0;
            }

            // 2. Xóa task gốc
            int deletedCount = db.delete(TABLE_TASK, COL_TASK_ID + " = ?",
                    new String[]{String.valueOf(taskId)});

            // 3. Xóa TẤT CẢ bản sao (có cùng title + start + end + recurringDays)
            String deleteQuery = COL_TASK_TITLE + " = ? AND " +
                    COL_TASK_START + " = ? AND " +
                    COL_TASK_END + " = ? AND " +
                    COL_RECURRING_DAYS + " = ? AND " +
                    COL_TASK_ID + " != ?";

            int copiesDeleted = db.delete(TABLE_TASK, deleteQuery, new String[]{
                    originalTask.getTaskTitle(),
                    originalTask.getTaskStart(),
                    originalTask.getTaskEnd(),
                    originalTask.getRecurringDays(),
                    String.valueOf(taskId)
            });

            db.setTransactionSuccessful();

            int totalDeleted = deletedCount + copiesDeleted;
            Log.d("DatabaseHelper", "Đã xóa task " + taskId + " và " + copiesDeleted + " bản sao (tổng: " + totalDeleted + ")");

            return totalDeleted;

        } catch (Exception e) {
            Log.e("DatabaseHelper", "Lỗi deleteTaskWithCopies", e);
            return 0;
        } finally {
            db.endTransaction();
        }
    }


    // Xóa tất cả task
    public int deleteAllTasks() {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_TASK, null, null);
        Log.d("DatabaseHelper", "Đã xóa TẤT CẢ tasks");
        return result;
    }


    // ==================== HELPER METHODS ====================










    // ======= CALL BACK

    // Tính toán các ngày lặp lại
    private ArrayList<LocalDate> calculateRepeatDates(LocalDate startDate, LocalDate endDate, String repeatMode) {
        ArrayList<LocalDate> dates = new ArrayList<>();
        LocalDate currentDate = startDate;

        switch (repeatMode) {
            case "Hằng ngày":
                currentDate = startDate.plusDays(1);
                while (!currentDate.isAfter(endDate)) {
                    dates.add(currentDate);
                    currentDate = currentDate.plusDays(1);
                }
                break;

            case "Theo tuần":
                currentDate = startDate.plusWeeks(1);
                while (!currentDate.isAfter(endDate)) {
                    dates.add(currentDate);
                    currentDate = currentDate.plusWeeks(1);
                }
                break;

            case "Theo tháng":
                currentDate = startDate.plusMonths(1);
                while (!currentDate.isAfter(endDate)) {
                    try {
                        LocalDate targetDate = LocalDate.of(
                                currentDate.getYear(),
                                currentDate.getMonthValue(),
                                startDate.getDayOfMonth()
                        );
                        dates.add(targetDate);
                    } catch (Exception e) {
                        // Nếu ngày không hợp lệ (vd: 31/2), lấy ngày cuối tháng
                        LocalDate lastDayOfMonth = currentDate.withDayOfMonth(
                                currentDate.lengthOfMonth()
                        );
                        dates.add(lastDayOfMonth);
                    }
                    currentDate = currentDate.plusMonths(1);
                }
                break;
        }

        Log.d("DatabaseHelper", "Tính toán " + dates.size() + " ngày lặp cho chế độ: " + repeatMode);
        return dates;
    }

    // Trích xuất Task từ Cursor
    private Task extractTaskFromCursor(Cursor cursor) {
        Task task = new Task();
        task.setTaskId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)));
        task.setUserEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_USER_EMAIL)));
        task.setTaskStart(cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_START)));
        task.setTaskEnd(cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_END)));
        task.setTaskTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE)));
        task.setTaskNote(cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_NOTE)));
        task.setTypeNotification(cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE_NOTIFICATION)));
        task.setRecurringDays(cursor.getString(cursor.getColumnIndexOrThrow(COL_RECURRING_DAYS)));

        // Lấy tag
        int tagIndex = cursor.getColumnIndex(COL_TAG);
        if (tagIndex != -1) {
            task.setTag(cursor.getString(tagIndex));
        }

        // Convert String -> LocalDate
        String dateString = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
        if (dateString != null && !dateString.isEmpty()) {
            task.setDate(LocalDate.parse(dateString));
        } else {
            task.setDate(LocalDate.now());
        }

        // Lấy is_check
        int isCheckInt = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_CHECK));
        task.setCheck(isCheckInt == 1);

        return task;
    }

    // Clone task (tạo bản sao)
    private Task cloneTask(Task original) {
        Task clone = new Task();
        clone.setUserEmail(original.getUserEmail());
        clone.setTaskStart(original.getTaskStart());
        clone.setTaskEnd(original.getTaskEnd());
        clone.setTaskTitle(original.getTaskTitle());
        clone.setTaskNote(original.getTaskNote());
        clone.setTypeNotification(original.getTypeNotification());
        clone.setRecurringDays(original.getRecurringDays());
        clone.setDate(original.getDate());
        clone.setCheck(original.isCheck());
        clone.setTag(original.getTag());
        return clone;
    }











    // ==================== JSON IMPORT/EXPORT ====================

    // Xuất toàn bộ database thành JSON
    public String exportToJson() {
        SQLiteDatabase db = this.getReadableDatabase();
        JSONObject jsonDatabase = new JSONObject();

        try {
            Cursor cursorTask = db.rawQuery("SELECT * FROM " + TABLE_TASK, null);
            jsonDatabase.put(TABLE_TASK, cursorToJsonArray(cursorTask));
            cursorTask.close();

            String jsonString = jsonDatabase.toString();
            Log.d("DatabaseHelper", "Export JSON thành công. Kích thước: " + (jsonString.length() / 1024) + " KB");

            return jsonString;

        } catch (Exception e) {
            Log.e("DatabaseHelper", "Lỗi export JSON", e);
            return null;
        }
    }

    // Chuyển Cursor thành JSONArray
    private JSONArray cursorToJsonArray(Cursor cursor) throws Exception {
        JSONArray jsonArray = new JSONArray();

        while (cursor.moveToNext()) {
            JSONObject jsonRow = new JSONObject();

            for (int i = 0; i < cursor.getColumnCount(); i++) {
                String columnName = cursor.getColumnName(i);

                int columnType = cursor.getType(i);
                switch (columnType) {
                    case Cursor.FIELD_TYPE_NULL:
                        jsonRow.put(columnName, JSONObject.NULL);
                        break;
                    case Cursor.FIELD_TYPE_INTEGER:
                        jsonRow.put(columnName, cursor.getLong(i));
                        break;
                    case Cursor.FIELD_TYPE_FLOAT:
                        jsonRow.put(columnName, cursor.getDouble(i));
                        break;
                    case Cursor.FIELD_TYPE_STRING:
                        jsonRow.put(columnName, cursor.getString(i));
                        break;
                }
            }

            jsonArray.put(jsonRow);
        }

        return jsonArray;
    }

    // Import database từ JSON
    public boolean importFromJson(String jsonString) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            JSONObject jsonDatabase = new JSONObject(jsonString);

            db.beginTransaction();

            // Xóa dữ liệu cũ
            db.execSQL("DELETE FROM " + TABLE_TASK);

            // Import bảng TASK
            if (jsonDatabase.has(TABLE_TASK)) {
                JSONArray taskArray = jsonDatabase.getJSONArray(TABLE_TASK);
                for (int i = 0; i < taskArray.length(); i++) {
                    JSONObject taskObj = taskArray.getJSONObject(i);
                    ContentValues values = new ContentValues();
                    values.put(COL_TASK_ID, taskObj.getInt(COL_TASK_ID));
                    values.put(COL_TASK_USER_EMAIL, taskObj.optString(COL_TASK_USER_EMAIL, null));
                    values.put(COL_TASK_START, taskObj.getString(COL_TASK_START));
                    values.put(COL_TASK_END, taskObj.getString(COL_TASK_END));
                    values.put(COL_TASK_TITLE, taskObj.optString(COL_TASK_TITLE, ""));
                    values.put(COL_TASK_NOTE, taskObj.optString(COL_TASK_NOTE, ""));
                    values.put(COL_TYPE_NOTIFICATION, taskObj.getString(COL_TYPE_NOTIFICATION));
                    values.put(COL_RECURRING_DAYS, taskObj.optString(COL_RECURRING_DAYS, ""));
                    values.put(COL_DATE, taskObj.optString(COL_DATE, LocalDate.now().toString()));
                    values.put(COL_IS_CHECK, taskObj.optInt(COL_IS_CHECK, 0));
                    values.put(COL_TAG, taskObj.optString(COL_TAG, null));
                    db.insert(TABLE_TASK, null, values);
                }
            }

            db.setTransactionSuccessful();
            Log.d("DatabaseHelper", "Import JSON thành công");
            return true;

        } catch (Exception e) {
            Log.e("DatabaseHelper", "Lỗi import JSON", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }
}



















































































































