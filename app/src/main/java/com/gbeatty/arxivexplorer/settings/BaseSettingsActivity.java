package com.gbeatty.arxivexplorer.settings;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;

import com.gbeatty.arxivexplorer.R;
import com.gbeatty.arxivexplorer.base.EdgeToEdge;

public abstract class BaseSettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        EdgeToEdge.applyInsets(findViewById(R.id.root), findViewById(R.id.settings_content));
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    protected void showSettings(Fragment fragment) {
        getSupportFragmentManager().beginTransaction().replace(R.id.settings_content, fragment).commit();
    }

    /**
     * The settings have no icons, so do not indent them as if they had.
     */
    static void hideIconSpace(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            preference.setIconSpaceReserved(false);
            if (preference instanceof PreferenceGroup) hideIconSpace((PreferenceGroup) preference);
        }
    }
}
