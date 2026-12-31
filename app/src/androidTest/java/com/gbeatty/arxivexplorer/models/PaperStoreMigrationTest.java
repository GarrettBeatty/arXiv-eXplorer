package com.gbeatty.arxivexplorer.models;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.database.DatabaseErrorHandler;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.util.List;

/**
 * People's favorites must survive an update. These databases are laid out as older versions of
 * the app, which used Sugar ORM, wrote them. Uses its own folder, not the app's real data.
 */
@RunWith(AndroidJUnit4.class)
public class PaperStoreMigrationTest {

    private File folder;
    private Context context;
    private PaperStore store;

    @Before
    public void setUp() {
        Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
        folder = new File(app.getCacheDir(), "migration-test");
        folder.mkdirs();
        SQLiteDatabase.deleteDatabase(databaseFile());
        context = new ContextWrapper(app) {
            @Override
            public File getDatabasePath(String name) {
                return new File(folder, name);
            }

            @Override
            public SQLiteDatabase openOrCreateDatabase(String name, int mode,
                                                       SQLiteDatabase.CursorFactory factory,
                                                       DatabaseErrorHandler errorHandler) {
                return SQLiteDatabase.openOrCreateDatabase(getDatabasePath(name).getPath(), factory, errorHandler);
            }
        };
    }

    @After
    public void tearDown() {
        if (store != null) store.close();
        SQLiteDatabase.deleteDatabase(databaseFile());
    }

    private File databaseFile() {
        return new File(folder, PaperStore.DATABASE_NAME);
    }

    private void createOldDatabase(int version, String... statements) {
        try (SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(databaseFile(), null)) {
            for (String sql : statements) db.execSQL(sql);
            db.setVersion(version);
        }
        store = new PaperStore(context);
    }

    /**
     * Version 24: app versions 4.0.4 to 4.1.1. The table is copied from a database the real
     * Sugar ORM 1.3 created.
     */
    @Test
    public void keepsEverythingFrom411() {
        createOldDatabase(24,
                "CREATE TABLE PAPER ( ID INTEGER PRIMARY KEY AUTOINCREMENT , AUTHOR TEXT, CATEGORIES TEXT, "
                        + "DOWNLOADED INTEGER, FAVORITED INTEGER, PAPER_ID TEXT, PAPER_URL TEXT, PDF_URL TEXT, "
                        + "PUBLISHED_DATE TEXT, READ INTEGER, SUMMARY TEXT, TITLE TEXT, UPDATED_DATE TEXT )",
                "INSERT INTO PAPER VALUES (1,'Ann','cs.LG',0,1,'1.1v1','http://a/1','http://p/1','06.10.2019',1,'Sum','One','06.11.2019')",
                "INSERT INTO PAPER VALUES (2,'Ann','cs.LG',0,0,'1.1v1','http://a/1','http://p/1','06.10.2019',0,'Sum','One','06.11.2019')",
                "INSERT INTO PAPER VALUES (3,'null','null',1,1,'2.2v1','null','null','null',0,'null','Two','null')");

        List<Paper> favorites = store.getFavorites();
        assertEquals(2, favorites.size());
        assertEquals("Two", favorites.get(0).getTitle());
        assertNull(favorites.get(0).getPDFURL());

        Paper one = favorites.get(1);
        assertEquals("One", one.getTitle());
        assertEquals("Ann", one.getAuthor());
        assertEquals("Sum", one.getSummary());
        assertEquals("cs.LG", one.getCategories());
        assertEquals("06.10.2019", one.getPublishedDate());
        assertEquals("06.11.2019", one.getUpdatedDate());
        assertEquals("http://p/1", one.getPDFURL());
        assertEquals("http://a/1", one.getPaperURL());
        assertTrue(store.isRead("1.1v1"));

        assertEquals(1, store.getDownloaded().size());
        assertEquals(3, DatabaseUtils.queryNumEntries(store.getReadableDatabase(), "PAPER"));
    }

    /**
     * Version 22: app versions around 3.5, without READ and PAPER_URL.
     */
    @Test
    public void addsMissingColumnsToOlderDatabase() {
        createOldDatabase(22,
                "CREATE TABLE PAPER ( ID INTEGER PRIMARY KEY AUTOINCREMENT , AUTHOR TEXT, CATEGORIES TEXT, "
                        + "DOWNLOADED INTEGER, FAVORITED INTEGER, PAPER_ID TEXT, PDF_URL TEXT, "
                        + "PUBLISHED_DATE TEXT, SUMMARY TEXT, TITLE TEXT, UPDATED_DATE TEXT )",
                "INSERT INTO PAPER VALUES (1,'Ann','cs.LG',0,1,'1.1v1','http://p/1','06.10.2019','Sum','One','06.11.2019')");

        Paper paper = store.getFavorites().get(0);
        assertEquals("One", paper.getTitle());
        assertNull(paper.getPaperURL());
        assertFalse(store.isRead("1.1v1"));
        store.setRead(paper);
        assertTrue(store.isRead("1.1v1"));
        assertTrue(store.isFavorited("1.1v1"));
    }

    @Test
    public void unfavoriteClearsDuplicateRows() {
        createOldDatabase(24,
                "CREATE TABLE PAPER ( ID INTEGER PRIMARY KEY AUTOINCREMENT , AUTHOR TEXT, CATEGORIES TEXT, "
                        + "DOWNLOADED INTEGER, FAVORITED INTEGER, PAPER_ID TEXT, PAPER_URL TEXT, PDF_URL TEXT, "
                        + "PUBLISHED_DATE TEXT, READ INTEGER, SUMMARY TEXT, TITLE TEXT, UPDATED_DATE TEXT )",
                "INSERT INTO PAPER (FAVORITED, DOWNLOADED, PAPER_ID, TITLE) VALUES (1, 1, '1.1v1', 'One')",
                "INSERT INTO PAPER (FAVORITED, DOWNLOADED, PAPER_ID, TITLE) VALUES (1, 0, '1.1v1', 'One')");

        Paper paper = store.getFavorites().get(0);
        store.setFavorited(paper, false);
        assertFalse(store.isFavorited("1.1v1"));
        assertTrue(store.isDownloaded("1.1v1"));
        store.setFavorited(paper, true);
        assertEquals(1, store.getFavorites().size());
    }

    @Test
    public void newInstallStartsEmptyAndSaves() {
        store = new PaperStore(context);
        assertTrue(store.getFavorites().isEmpty());
        Paper paper = new Paper("T", "A", "S", "01.02.2020", "01.01.2020", "3.3v1", "https://p", "cs.AI", "https://a");
        store.setFavorited(paper, true);
        store.setDownloaded(paper, true);
        assertEquals(1, store.getFavorites().size());
        assertEquals(1, DatabaseUtils.queryNumEntries(store.getReadableDatabase(), "PAPER"));
    }
}
