package com.gbeatty.arxivexplorer.main;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.preference.PreferenceManager;

import com.gbeatty.arxivexplorer.BuildConfig;
import com.gbeatty.arxivexplorer.R;
import com.gbeatty.arxivexplorer.ads.AdBanner;
import com.gbeatty.arxivexplorer.ads.Ads;
import com.gbeatty.arxivexplorer.privacy.Statistics;
import com.gbeatty.arxivexplorer.base.BaseFragment;
import com.gbeatty.arxivexplorer.base.EdgeToEdge;
import com.gbeatty.arxivexplorer.category.CategoriesFragment;
import com.gbeatty.arxivexplorer.dashboard.DashboardFragment;
import com.gbeatty.arxivexplorer.donate.Donations;
import com.gbeatty.arxivexplorer.downloaded.DownloadedFragment;
import com.gbeatty.arxivexplorer.favorites.FavoritesFragment;
import com.gbeatty.arxivexplorer.helpers.Tags;
import com.gbeatty.arxivexplorer.models.Category;
import com.gbeatty.arxivexplorer.paper.list.PapersFragment;
import com.gbeatty.arxivexplorer.search.SearchFragment;
import com.gbeatty.arxivexplorer.settings.SettingsActivity;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity implements MainView, BaseFragment.ActivityListener, SharedPreferencesView {

    private static final String FEEDBACK_EMAIL = "garrettbdev@gmail.com";

    private BottomNavigationView bottomBarView;
    private AdBanner adBanner;
    private Donations donations;
    private MainPresenter presenter;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        presenter = new MainPresenter(this, this);
        bottomBarView = findViewById(R.id.navigation);
        EdgeToEdge.applyInsets(findViewById(R.id.root), bottomBarView);
        setSupportActionBar(findViewById(R.id.toolbar));

        bottomBarView.setOnItemSelectedListener(item -> {
            presenter.onNavigationItemSelected(item.getItemId());
            return true;
        });
        bottomBarView.setOnItemReselectedListener(item -> presenter.onNavigationItemSelected(item.getItemId()));

        // Back can lead to a screen of another tab. The entry it removes is only gone afterwards.
        getSupportFragmentManager().addOnBackStackChangedListener(new FragmentManager.OnBackStackChangedListener() {
            @Override
            public void onBackStackChanged() {
                bottomBarView.post(MainActivity.this::selectCurrentTab);
            }

            @Override
            public void onBackStackChangeCommitted(@NonNull Fragment fragment, boolean pop) {
                bottomBarView.post(MainActivity.this::selectCurrentTab);
            }
        });

        if (savedInstanceState == null) presenter.switchToDashboardFragment();

        adBanner = new AdBanner(this, findViewById(R.id.ad_area), findViewById(R.id.ad_container));
        donations = new Donations(this);
        if (savedInstanceState == null) donations.remindSometimes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Here and not in onCreate, so the setting takes effect on return from the settings.
        Statistics.update(this);
        Ads.start(this);
        adBanner.resume();
    }

    @Override
    protected void onPause() {
        adBanner.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        adBanner.destroy();
        donations.destroy();
        super.onDestroy();
    }

    /**
     * Highlights the tab the current screen was opened from: the last tab on the way here.
     */
    private void selectCurrentTab() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        int tab = R.id.navigation_dashboard;
        for (int i = 0; i < fragmentManager.getBackStackEntryCount(); i++) {
            String name = fragmentManager.getBackStackEntryAt(i).getName();
            if (Tags.FAVORITES_FRAGMENT_TAG.equals(name)) tab = R.id.navigation_favorites;
            else if (Tags.DOWNLOADED_FRAGMENT_TAG.equals(name)) tab = R.id.navigation_downloaded;
            else if (Tags.MAIN_CATEGORIES_TAG.equals(name)) tab = R.id.navigation_browse;
        }
        bottomBarView.getMenu().findItem(tab).setChecked(true);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem searchItem = menu.findItem(R.id.menu_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint(getString(R.string.search_hint));
        searchView.setMaxWidth(Integer.MAX_VALUE);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchItem.collapseActionView();
                presenter.onQueryTextSubmit(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_settings) {
            presenter.navigationSettingsClicked();
            return true;
        } else if (id == R.id.menu_rating) {
            presenter.navigationRatingClicked();
            return true;
        } else if (id == R.id.menu_feedback) {
            presenter.navigationFeedbackClicked();
            return true;
        } else if (id == R.id.menu_donate) {
            presenter.navigationDonateClicked();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void switchToCategoriesFragment(Category[] categories, String tag) {
        showFragment(R.id.content, CategoriesFragment.newInstance(categories), tag);
    }

    @Override
    public void switchToFavoritesFragment(String tag) {
        showFragment(R.id.content, FavoritesFragment.newInstance(), tag);
    }

    @Override
    public void switchToDashboardFragment(String tag) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        if (fragmentManager.findFragmentByTag(tag) == null) {
            // The dashboard is the start screen: not on the back stack, so back leaves the app.
            fragmentManager.beginTransaction()
                    .replace(R.id.content, DashboardFragment.newInstance(), tag)
                    .commitNow();
        } else {
            fragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }
    }

    @Override
    public void switchToSearchFragment(String searchQuery, String tag) {
        // Drop the previous results, or they would be shown again instead of the new ones.
        getSupportFragmentManager().popBackStackImmediate(tag, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        showFragment(R.id.content, SearchFragment.newInstance(searchQuery), tag);
    }

    @Override
    public void switchToDownloadedFragment(String tag) {
        showFragment(R.id.content, DownloadedFragment.newInstance(), tag);
    }

    @Override
    public void refreshPaperList() {
        PapersFragment fragment = (PapersFragment) getCurrentFragment();
        fragment.getPresenter().navigationRefreshClicked();
    }

    @Override
    public Fragment getCurrentFragment() {
        return getSupportFragmentManager().findFragmentById(R.id.content);
    }

    @Override
    public void goToSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    @Override
    public void goToRating() {
        String id = BuildConfig.APPLICATION_ID;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + id)));
        } catch (ActivityNotFoundException e) {
            openOrExplain(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + id)), R.string.no_browser);
        }
    }

    @Override
    public void goToFeedback() {
        openOrExplain(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                .putExtra(Intent.EXTRA_EMAIL, new String[]{FEEDBACK_EMAIL})
                .putExtra(Intent.EXTRA_SUBJECT, "arXiv eXplorer Feedback"), R.string.no_email_client);
    }

    @Override
    public void goToDonate() {
        donations.showAmounts();
    }

    private void openOrExplain(Intent intent, int errorText) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, errorText, Toast.LENGTH_SHORT).show();
        }
    }

    // Method used to show a fragment in a Container View inside the Activity
    @Override
    public void showFragment(int fragmentContainerId, BaseFragment fragment, String backStateName) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        boolean fragmentPopped = fragmentManager.popBackStackImmediate(backStateName, 0);
        if (!fragmentPopped) {
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.setCustomAnimations(R.anim.enter, R.anim.exit, R.anim.pop_enter, R.anim.pop_exit);
            transaction.replace(fragmentContainerId, fragment, backStateName);
            transaction.addToBackStack(backStateName);
            transaction.commit();
            fragmentManager.executePendingTransactions();
        }
    }

    @Override
    public boolean isDashboardCategoryChecked(String categoryName) {
        return preferences.getBoolean(categoryName, true);
    }

    @Override
    public boolean isLastUpdatedDate() {
        return getSortBy().equals(getString(R.string.lastUpdatedDate));
    }

    @Override
    public boolean isRelevanceDate() {
        return getSortBy().equals(getString(R.string.relevance));
    }

    @Override
    public boolean isPublishedDate() {
        return getSortBy().equals(getString(R.string.submittedDate));
    }

    @Override
    public boolean isRenderLatex() {
        return preferences.getBoolean(getString(R.string.render_latex_key), getResources().getBoolean(R.bool.render_latex_default));
    }

    @Override
    public boolean isReadIndicator() {
        return preferences.getBoolean(getString(R.string.read_key), getResources().getBoolean(R.bool.read_default));
    }

    @Override
    public boolean isShowAbstract() {
        return preferences.getBoolean(getString(R.string.show_abstract_key), getResources().getBoolean(R.bool.show_abstract_default));
    }

    @Override
    public String getSortOrder() {
        return preferences.getString(getString(R.string.sort_order_list_key), getString(R.string.sort_order_default));
    }

    @Override
    public String getSortBy() {
        return preferences.getString(getString(R.string.sort_by_list_key), getString(R.string.sort_by_default));
    }

    @Override
    public int getMaxResult() {
        int standard = getResources().getInteger(R.integer.max_results_default);
        try {
            int chosen = Integer.parseInt(preferences.getString(getString(R.string.max_results_key), ""));
            return chosen > 0 ? chosen : standard;
        } catch (NumberFormatException e) {
            // Never set, or the field was left empty.
            return standard;
        }
    }
}
