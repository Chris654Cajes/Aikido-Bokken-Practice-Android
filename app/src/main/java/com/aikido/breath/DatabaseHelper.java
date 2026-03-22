package com.aikido.breath;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "kokyu_sessions.db";
    private static final int DB_VERSION = 1;

    // Table: breathing_cycles — one row per breath cycle attempt
    private static final String TABLE_CYCLES = "breathing_cycles";
    private static final String COL_ID = "id";
    private static final String COL_SESSION_ID = "session_id";
    private static final String COL_TIMESTAMP = "timestamp";
    private static final String COL_CYCLE_NUM = "cycle_number";
    private static final String COL_IS_CORRECT = "is_correct";
    private static final String COL_INHALE_VOLUME = "inhale_volume";
    private static final String COL_HOLD_VOLUME = "hold_volume";
    private static final String COL_EXHALE_VOLUME = "exhale_volume";
    private static final String COL_NOTES = "notes";

    // Table: sessions — summary per practice session
    private static final String TABLE_SESSIONS = "sessions";
    private static final String COL_SES_ID = "id";
    private static final String COL_SES_START = "start_time";
    private static final String COL_SES_END = "end_time";
    private static final String COL_SES_CORRECT = "correct_count";
    private static final String COL_SES_INCORRECT = "incorrect_count";
    private static final String COL_SES_ACCURACY = "accuracy_percent";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (instance == null) {
            instance = new DatabaseHelper(ctx.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_SESSIONS + " (" +
                COL_SES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SES_START + " INTEGER NOT NULL, " +
                COL_SES_END + " INTEGER, " +
                COL_SES_CORRECT + " INTEGER DEFAULT 0, " +
                COL_SES_INCORRECT + " INTEGER DEFAULT 0, " +
                COL_SES_ACCURACY + " REAL DEFAULT 0" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_CYCLES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SESSION_ID + " INTEGER NOT NULL, " +
                COL_TIMESTAMP + " INTEGER NOT NULL, " +
                COL_CYCLE_NUM + " INTEGER NOT NULL, " +
                COL_IS_CORRECT + " INTEGER NOT NULL, " +
                COL_INHALE_VOLUME + " REAL DEFAULT 0, " +
                COL_HOLD_VOLUME + " REAL DEFAULT 0, " +
                COL_EXHALE_VOLUME + " REAL DEFAULT 0, " +
                COL_NOTES + " TEXT, " +
                "FOREIGN KEY(" + COL_SESSION_ID + ") REFERENCES " + TABLE_SESSIONS + "(" + COL_SES_ID + ")" +
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CYCLES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        onCreate(db);
    }

    // ── Session management ──────────────────────────────────────────────────

    public long startSession() {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SES_START, System.currentTimeMillis());
        return db.insert(TABLE_SESSIONS, null, cv);
    }

    public void endSession(long sessionId, int correct, int incorrect) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SES_END, System.currentTimeMillis());
        cv.put(COL_SES_CORRECT, correct);
        cv.put(COL_SES_INCORRECT, incorrect);
        double total = correct + incorrect;
        double accuracy = total > 0 ? (correct / total) * 100.0 : 0;
        cv.put(COL_SES_ACCURACY, accuracy);
        db.update(TABLE_SESSIONS, cv, COL_SES_ID + "=?", new String[]{String.valueOf(sessionId)});
    }

    // ── Cycle recording ─────────────────────────────────────────────────────

    public void recordCycle(long sessionId, int cycleNum, boolean isCorrect,
                             float inhaleVol, float holdVol, float exhaleVol, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SESSION_ID, sessionId);
        cv.put(COL_TIMESTAMP, System.currentTimeMillis());
        cv.put(COL_CYCLE_NUM, cycleNum);
        cv.put(COL_IS_CORRECT, isCorrect ? 1 : 0);
        cv.put(COL_INHALE_VOLUME, inhaleVol);
        cv.put(COL_HOLD_VOLUME, holdVol);
        cv.put(COL_EXHALE_VOLUME, exhaleVol);
        cv.put(COL_NOTES, notes);
        db.insert(TABLE_CYCLES, null, cv);
    }

    // ── Query helpers ────────────────────────────────────────────────────────

    public List<SessionRecord> getAllSessions() {
        List<SessionRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_SESSIONS, null, null, null, null, null,
                COL_SES_START + " DESC");
        if (c.moveToFirst()) {
            do {
                SessionRecord r = new SessionRecord();
                r.id = c.getLong(c.getColumnIndexOrThrow(COL_SES_ID));
                r.startTime = c.getLong(c.getColumnIndexOrThrow(COL_SES_START));
                r.endTime = c.getLong(c.getColumnIndexOrThrow(COL_SES_END));
                r.correctCount = c.getInt(c.getColumnIndexOrThrow(COL_SES_CORRECT));
                r.incorrectCount = c.getInt(c.getColumnIndexOrThrow(COL_SES_INCORRECT));
                r.accuracyPercent = c.getDouble(c.getColumnIndexOrThrow(COL_SES_ACCURACY));
                list.add(r);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public int getTodaySessionCount() {
        SQLiteDatabase db = getReadableDatabase();
        long startOfDay = getStartOfDay();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SESSIONS +
                " WHERE " + COL_SES_START + " >= ?", new String[]{String.valueOf(startOfDay)});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public double getOverallAccuracy() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_SES_CORRECT + "), SUM(" + COL_SES_INCORRECT + ") FROM " + TABLE_SESSIONS, null);
        double accuracy = 0;
        if (c.moveToFirst()) {
            int correct = c.getInt(0);
            int incorrect = c.getInt(1);
            double total = correct + incorrect;
            if (total > 0) accuracy = (correct / total) * 100.0;
        }
        c.close();
        return accuracy;
    }

    public int getBestStreak() {
        // Returns the count of the longest consecutive-correct-cycle streak across all time
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_CYCLES, new String[]{COL_IS_CORRECT},
                null, null, null, null, COL_TIMESTAMP + " ASC");
        int best = 0, current = 0;
        if (c.moveToFirst()) {
            do {
                if (c.getInt(0) == 1) {
                    current++;
                    if (current > best) best = current;
                } else {
                    current = 0;
                }
            } while (c.moveToNext());
        }
        c.close();
        return best;
    }

    public void clearAll() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CYCLES, null, null);
        db.delete(TABLE_SESSIONS, null, null);
    }

    private long getStartOfDay() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    // ── Data model ───────────────────────────────────────────────────────────

    public static class SessionRecord {
        public long id;
        public long startTime;
        public long endTime;
        public int correctCount;
        public int incorrectCount;
        public double accuracyPercent;
    }
}
