package com.gbeatty.arxivexplorer.settings;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.DialogPreference;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;

import com.gbeatty.arxivexplorer.App;
import com.gbeatty.arxivexplorer.R;
import com.gbeatty.arxivexplorer.ads.Ads;
import com.gbeatty.arxivexplorer.privacy.Statistics;
import com.gbeatty.arxivexplorer.helpers.PaperFiles;
import com.gbeatty.arxivexplorer.models.PaperStore;

public class SettingsActivity extends BaseSettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) showSettings(new PrefsFragment());
    }

    public static class PrefsFragment extends PreferenceFragmentCompat implements SettingsView {

        SettingsPresenter presenter;

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            presenter = new SettingsPresenter(this);

            PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(requireContext());

            //DASHBOARD PREFERENCES
            PreferenceCategory dashboardCategory = new PreferenceCategory(requireContext());
            dashboardCategory.setTitle(R.string.dashboard_preferences);
            screen.addPreference(dashboardCategory);

            Preference dashboardPreferences = new Preference(requireContext());
            dashboardPreferences.setKey(getString(R.string.dashboard_preferences_key));
            dashboardPreferences.setTitle(R.string.pref_title_dashboard_preferences);

            dashboardCategory.addPreference(dashboardPreferences);

            //END DASHBOARD PREFERENCES

            PreferenceCategory generalCategory = new PreferenceCategory(requireContext());
            generalCategory.setTitle(R.string.general_preferences);

            screen.addPreference(generalCategory);

            ListPreference sortBy = new ListPreference(requireContext());
            sortBy.setDefaultValue(getResources().getString(R.string.sort_by_default));
            sortBy.setEntries(R.array.pref_sort_by_list_titles);
            sortBy.setEntryValues(R.array.pref_sort_by_list_values);
            sortBy.setKey(getString(R.string.sort_by_list_key));
            sortBy.setTitle(R.string.pref_title_sort_by);

            ListPreference sortOrder = new ListPreference(requireContext());
            sortOrder.setDefaultValue(getResources().getString(R.string.sort_order_default));
            sortOrder.setEntries(R.array.pref_sort_order_list_titles);
            sortOrder.setEntryValues(R.array.pref_sort_order_list_values);
            sortOrder.setKey(getString(R.string.sort_order_list_key));
            sortOrder.setTitle(R.string.pref_title_sort_order);

            EditTextPreference maxResults = new EditTextPreference(requireContext());
            maxResults.setDefaultValue(String.valueOf(getResources().getInteger(R.integer.max_results_default)));
            maxResults.setKey(getString(R.string.max_results_key));
            maxResults.setTitle(R.string.pref_title_max_results);
            maxResults.setOnBindEditTextListener(editText -> {
                editText.setInputType(InputType.TYPE_CLASS_NUMBER);
                // Changing the input type moves the cursor to the front.
                editText.setSelection(editText.length());
            });

            Preference deleteDownloadedPapers = new Preference(requireContext());
            deleteDownloadedPapers.setKey(getString(R.string.delete_downloaded_papers_key));
            deleteDownloadedPapers.setTitle(R.string.pref_title_clear_downloads);

            SwitchPreferenceCompat showAbstract = new SwitchPreferenceCompat(requireContext());
            showAbstract.setDefaultValue(getResources().getBoolean(R.bool.show_abstract_default));
            showAbstract.setKey(getString(R.string.show_abstract_key));
            showAbstract.setTitle(R.string.pref_title_show_abstract);

            SwitchPreferenceCompat darkMode = new SwitchPreferenceCompat(requireContext());
            darkMode.setDefaultValue(getResources().getBoolean(R.bool.dark_mode_default));
            darkMode.setKey(getString(R.string.dark_mode_key));
            darkMode.setTitle(R.string.pref_title_dark_mode);

            SwitchPreferenceCompat latex = new SwitchPreferenceCompat(requireContext());
            latex.setDefaultValue(getResources().getBoolean(R.bool.render_latex_default));
            latex.setKey(getString(R.string.render_latex_key));
            latex.setTitle(R.string.pref_title_latex);

            SwitchPreferenceCompat read = new SwitchPreferenceCompat(requireContext());
            read.setDefaultValue(getResources().getBoolean(R.bool.read_default));
            read.setKey(getString(R.string.read_key));
            read.setTitle(R.string.pref_title_read);

            SwitchPreferenceCompat ads = new SwitchPreferenceCompat(requireContext());
            ads.setDefaultValue(true);
            ads.setKey(getString(R.string.ad_key));
            ads.setTitle(R.string.pref_title_ads);

            generalCategory.addPreference(sortBy);
            generalCategory.addPreference(sortOrder);
            generalCategory.addPreference(maxResults);
            generalCategory.addPreference(showAbstract);
            generalCategory.addPreference(darkMode);
            generalCategory.addPreference(latex);
            generalCategory.addPreference(read);
            generalCategory.addPreference(ads);
            SwitchPreferenceCompat statistics = new SwitchPreferenceCompat(requireContext());
            // Not stored by the switch itself: until it is used, the consent message decides.
            statistics.setPersistent(false);
            statistics.setTitle(R.string.pref_title_statistics);
            statistics.setSummary(R.string.pref_summary_statistics);
            statistics.setChecked(Statistics.isAllowed(requireContext()));
            statistics.setOnPreferenceChangeListener((preference, on) -> {
                Statistics.setAllowed(requireContext(), (Boolean) on);
                return true;
            });
            if (Statistics.isAvailable(requireContext())) generalCategory.addPreference(statistics);

            generalCategory.addPreference(deleteDownloadedPapers);

            sortBy.setSummaryProvider(ListPreference.SimpleSummaryProvider.getInstance());
            sortOrder.setSummaryProvider(ListPreference.SimpleSummaryProvider.getInstance());
            maxResults.setSummaryProvider(EditTextPreference.SimpleSummaryProvider.getInstance());
            for (Preference dialog : new Preference[]{sortBy, sortOrder, maxResults}) {
                ((DialogPreference) dialog).setDialogTitle(dialog.getTitle());
            }

            deleteDownloadedPapers.setOnPreferenceClickListener(preference -> {
                presenter.deleteDownloadedPapersClicked();
                return true;
            });

            dashboardPreferences.setOnPreferenceClickListener(preference -> {
                presenter.dashboardPreferencesClicked();
                return true;
            });

            darkMode.setOnPreferenceChangeListener((preference, dark) -> {
                App.setDarkMode((Boolean) dark);
                return true;
            });

            latex.setOnPreferenceChangeListener((preference, on) -> {
                if ((Boolean) on) showLatexWarning();
                return true;
            });

            if (Ads.isEnabled(requireContext()) && Ads.isPrivacyChoiceRequired(requireContext())) {
                Preference privacy = new Preference(requireContext());
                privacy.setTitle(R.string.pref_title_ad_privacy);
                privacy.setOnPreferenceClickListener(preference -> {
                    Ads.showPrivacyChoices(requireActivity(), () -> {
                        if (isAdded()) statistics.setChecked(Statistics.isAllowed(requireContext()));
                    });
                    return true;
                });
                generalCategory.addPreference(privacy);
            }

            Preference policy = new Preference(requireContext());
            policy.setTitle(R.string.pref_title_privacy_policy);
            policy.setOnPreferenceClickListener(preference -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.privacy_policy_url))));
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(getActivity(), R.string.privacy_policy_url, Toast.LENGTH_LONG).show();
                }
                return true;
            });
            generalCategory.addPreference(policy);

            hideIconSpace(screen);
            setPreferenceScreen(screen);
        }

        @Override
        public void deleteDownloadedPapers() {
            PaperFiles.deleteAll(requireContext().getFilesDir());
            PaperStore.get().clearDownloaded();
            Toast.makeText(getActivity(), "Deleted Downloaded Papers", Toast.LENGTH_SHORT).show();
        }

        @Override
        public void goToDashboardPreferences() {
            final Intent preferencesActivity = new Intent(getActivity(), DashboardSettingsActivity.class);
            preferencesActivity.putExtra("Dashboard Settings", "dashboard_settings");
            startActivity(preferencesActivity);
        }

        private void showLatexWarning() {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setMessage("Rendering Latex may affect performance.")
                    .setCancelable(false)
                    .setPositiveButton("OK", (dialog, id) -> {
                        //do things
                    });
            AlertDialog alert = builder.create();
            alert.show();
        }
    }
}
