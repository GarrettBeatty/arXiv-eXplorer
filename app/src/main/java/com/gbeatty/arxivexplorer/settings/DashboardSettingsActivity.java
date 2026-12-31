package com.gbeatty.arxivexplorer.settings;

import android.os.Bundle;

import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;

import com.gbeatty.arxivexplorer.arxivdata.Categories;
import com.gbeatty.arxivexplorer.models.Category;

public class DashboardSettingsActivity extends BaseSettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) showSettings(new DashboardPrefs());
    }

    public static class DashboardPrefs extends PreferenceFragmentCompat {

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(requireContext());

            PreferenceCategory dashboardCategories = new PreferenceCategory(requireContext());
            dashboardCategories.setTitle("Dashboard Categories");
            screen.addPreference(dashboardCategories);

            SwitchPreferenceCompat toggleAll = new SwitchPreferenceCompat(requireContext());
            toggleAll.setDefaultValue(true);
            toggleAll.setKey("toggle_all");
            toggleAll.setTitle("Toggle All");
            dashboardCategories.addPreference(toggleAll);

            for (Category category : Categories.CATEGORIES) {
                PreferenceCategory toggleCategory = new PreferenceCategory(requireContext());
                toggleCategory.setTitle(category.getName());
                screen.addPreference(toggleCategory);
                if (category.getSubCategories().length != 0) {
                    for (Category subCategory : category.getSubCategories()) {
                        SwitchPreferenceCompat sp = new SwitchPreferenceCompat(requireContext());
                        sp.setDefaultValue(true);
                        sp.setKey(subCategory.getShortName());
                        if (subCategory.getCatKey().equals("all")) {
                            sp.setTitle(category.getName() + " - " + "Toggle All");
                            sp.setOnPreferenceClickListener(preference -> {
                                for (int i = 0; i < toggleCategory.getPreferenceCount(); i++) {
                                    SwitchPreferenceCompat s = (SwitchPreferenceCompat) toggleCategory.getPreference(i);
                                    s.setChecked(sp.isChecked());
                                }
                                return false;
                            });
                        } else
                            sp.setTitle(subCategory.getShortName() + " - " + subCategory.getName());
                        toggleCategory.addPreference(sp);
                    }
                } else {
                    SwitchPreferenceCompat sp = new SwitchPreferenceCompat(requireContext());
                    sp.setDefaultValue(true);
                    sp.setKey(category.getShortName());
                    sp.setTitle(category.getShortName());
                    toggleCategory.addPreference(sp);
                }

            }
            hideIconSpace(screen);
            setPreferenceScreen(screen);

            toggleAll.setOnPreferenceClickListener(preference -> {
                for (int i = 0; i < screen.getPreferenceCount(); i++) {
                    PreferenceCategory preferenceCategory = (PreferenceCategory) screen.getPreference(i);
                    for (int j = 0; j < preferenceCategory.getPreferenceCount(); j++) {
                        SwitchPreferenceCompat s = (SwitchPreferenceCompat) preferenceCategory.getPreference(j);
                        s.setChecked(toggleAll.isChecked());
                    }

                }
                return true;
            });

        }
    }
}
