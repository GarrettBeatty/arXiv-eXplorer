package com.gbeatty.arxivexplorer.models;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Stores favorites, downloaded papers and read papers.
 * <p>
 * Up to version 4.1.1 the app used Sugar ORM. This class opens the same file (arxiv.db) and keeps
 * Sugar's table and column names, so what people saved with an older version is still there after
 * an update. Never drop or recreate the PAPER table here: it holds people's favorites.
 */
public final class PaperStore extends SQLiteOpenHelper {

    static final String DATABASE_NAME = "arxiv.db";
    /**
     * Sugar ORM wrote version 24 (22 and 15 in much older releases).
     */
    static final int DATABASE_VERSION = 25;

    private static final String TABLE = "PAPER";
    private static final String FAVORITED = "FAVORITED";
    private static final String DOWNLOADED = "DOWNLOADED";
    private static final String READ = "READ";

    /**
     * Every column except ID, with its type, exactly as Sugar ORM created them.
     */
    private static final String[][] COLUMNS = {
            {"TITLE", "TEXT"},
            {"SUMMARY", "TEXT"},
            {"UPDATED_DATE", "TEXT"},
            {"PUBLISHED_DATE", "TEXT"},
            {"PAPER_ID", "TEXT"},
            {"PDF_URL", "TEXT"},
            {"AUTHOR", "TEXT"},
            {DOWNLOADED, "INTEGER"},
            {FAVORITED, "INTEGER"},
            {READ, "INTEGER"},
            {"CATEGORIES", "TEXT"},
            {"PAPER_URL", "TEXT"},
    };

    private static PaperStore instance;

    PaperStore(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized void init(Context context) {
        if (instance == null) instance = new PaperStore(context.getApplicationContext());
    }

    public static synchronized PaperStore get() {
        if (instance == null) throw new IllegalStateException("PaperStore.init was not called");
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        StringBuilder sql = new StringBuilder("CREATE TABLE IF NOT EXISTS " + TABLE
                + " (ID INTEGER PRIMARY KEY AUTOINCREMENT");
        for (String[] column : COLUMNS) {
            sql.append(", ").append(column[0]).append(" ").append(column[1]);
        }
        db.execSQL(sql.append(")").toString());
    }

    /**
     * Keeps every row. Only adds what a database from an older version may lack.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onCreate(db);

        Set<String> existing = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + TABLE + ")", null)) {
            int name = c.getColumnIndexOrThrow("name");
            while (c.moveToNext()) existing.add(c.getString(name).toUpperCase(Locale.ROOT));
        }
        for (String[] column : COLUMNS) {
            if (!existing.contains(column[0])) {
                db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + column[0] + " " + column[1]);
            }
        }
    }

    public List<Paper> getFavorites() {
        return findWithFlag(FAVORITED);
    }

    public List<Paper> getDownloaded() {
        return findWithFlag(DOWNLOADED);
    }

    public boolean isFavorited(String paperID) {
        return hasFlag(paperID, FAVORITED);
    }

    public boolean isDownloaded(String paperID) {
        return hasFlag(paperID, DOWNLOADED);
    }

    public boolean isRead(String paperID) {
        return hasFlag(paperID, READ);
    }

    public void setFavorited(Paper paper, boolean favorited) {
        setFlag(paper, FAVORITED, favorited);
    }

    public void setDownloaded(Paper paper, boolean downloaded) {
        setFlag(paper, DOWNLOADED, downloaded);
    }

    public void setRead(Paper paper) {
        setFlag(paper, READ, true);
    }

    public void clearDownloaded() {
        ContentValues values = new ContentValues();
        values.put(DOWNLOADED, 0);
        getWritableDatabase().update(TABLE, values, null, null);
    }

    private List<Paper> findWithFlag(String flag) {
        List<Paper> papers = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, flag + " = 1",
                null, null, null, "ID DESC")) {
            while (c.moveToNext()) papers.add(readPaper(c));
        }
        return papers;
    }

    private boolean hasFlag(String paperID, String flag) {
        return DatabaseUtils.queryNumEntries(getReadableDatabase(), TABLE,
                "PAPER_ID = ? AND " + flag + " = 1", new String[]{paperID}) > 0;
    }

    /**
     * Older versions could save the same paper in several rows. A flag is set on one row, so the
     * paper is listed once, and cleared on all of them.
     */
    private void setFlag(Paper paper, String flag, boolean on) {
        String[] paperID = {paper.getPaperID()};
        ContentValues values = new ContentValues();
        values.put(flag, on ? 1 : 0);

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            if (!on) {
                db.update(TABLE, values, "PAPER_ID = ?", paperID);
            } else if (!hasFlag(paper.getPaperID(), flag)) {
                int updated = db.update(TABLE, values, "ID = (SELECT MIN(ID) FROM " + TABLE
                        + " WHERE PAPER_ID = ?)", paperID);
                if (updated == 0) {
                    ContentValues row = toRow(paper);
                    row.putAll(values);
                    db.insertOrThrow(TABLE, null, row);
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static ContentValues toRow(Paper paper) {
        ContentValues row = new ContentValues();
        row.put("TITLE", paper.getTitle());
        row.put("SUMMARY", paper.getSummary());
        row.put("UPDATED_DATE", paper.getUpdatedDate());
        row.put("PUBLISHED_DATE", paper.getPublishedDate());
        row.put("PAPER_ID", paper.getPaperID());
        row.put("PDF_URL", paper.getPDFURL());
        row.put("AUTHOR", paper.getAuthor());
        row.put("CATEGORIES", paper.getCategories());
        row.put("PAPER_URL", paper.getPaperURL());
        row.put(DOWNLOADED, 0);
        row.put(FAVORITED, 0);
        row.put(READ, 0);
        return row;
    }

    private static Paper readPaper(Cursor c) {
        return new Paper(
                text(c, "TITLE"),
                text(c, "AUTHOR"),
                text(c, "SUMMARY"),
                text(c, "UPDATED_DATE"),
                text(c, "PUBLISHED_DATE"),
                text(c, "PAPER_ID"),
                text(c, "PDF_URL"),
                text(c, "CATEGORIES"),
                text(c, "PAPER_URL"));
    }

    /**
     * Sugar ORM saved missing values as the text "null".
     */
    private static String text(Cursor c, String column) {
        String value = c.getString(c.getColumnIndexOrThrow(column));
        return "null".equals(value) ? null : value;
    }
}
