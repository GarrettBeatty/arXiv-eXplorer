package com.gbeatty.arxivexplorer;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

import com.gbeatty.arxivexplorer.models.PaperStore;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        PaperStore.init(this);
        setDarkMode(PreferenceManager.getDefaultSharedPreferences(this).getBoolean(
                getString(R.string.dark_mode_key), getResources().getBoolean(R.bool.dark_mode_default)));
    }

    public static void setDarkMode(boolean dark) {
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
