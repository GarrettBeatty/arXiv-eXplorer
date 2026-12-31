package com.gbeatty.arxivexplorer.main;

import com.gbeatty.arxivexplorer.R;
import com.gbeatty.arxivexplorer.arxivdata.Categories;
import com.gbeatty.arxivexplorer.base.BasePresenter;
import com.gbeatty.arxivexplorer.helpers.Tags;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;

class MainPresenter extends BasePresenter {

    private final MainView view;

    MainPresenter(MainView view, SharedPreferencesView sharedPreferencesView) {
        super(sharedPreferencesView);
        this.view = view;
    }

    /**
     * Opens a tab, or refreshes its list if it is already showing.
     */
    void onNavigationItemSelected(int id) {
        String current = view.getCurrentFragment().getTag();

        if (id == R.id.navigation_dashboard) {
            if (Tags.DASHBOARD_FRAGMENT_TAG.equals(current)) view.refreshPaperList();
            else switchToDashboardFragment();
        } else if (id == R.id.navigation_favorites) {
            if (Tags.FAVORITES_FRAGMENT_TAG.equals(current)) view.refreshPaperList();
            else switchToFavoritesFragment();
        } else if (id == R.id.navigation_downloaded) {
            if (Tags.DOWNLOADED_FRAGMENT_TAG.equals(current)) view.refreshPaperList();
            else switchToDownloadedFragment();
        } else if (id == R.id.navigation_browse) {
            if (!Tags.MAIN_CATEGORIES_TAG.equals(current)) switchToCategoriesFragment();
        }
    }

    private void switchToDownloadedFragment() {
        view.switchToDownloadedFragment(Tags.DOWNLOADED_FRAGMENT_TAG);
    }

    public void switchToCategoriesFragment() {
        view.switchToCategoriesFragment(Categories.CATEGORIES, Tags.MAIN_CATEGORIES_TAG);
    }

    private void switchToFavoritesFragment() {
        view.switchToFavoritesFragment(Tags.FAVORITES_FRAGMENT_TAG);
    }

    public void switchToDashboardFragment() {
        view.switchToDashboardFragment(Tags.DASHBOARD_FRAGMENT_TAG);
    }

    public void onQueryTextSubmit(String searchQuery) {
        view.switchToSearchFragment(searchQuery, Tags.SEARCH_RESULTS_TAG);
    }

    public void navigationSettingsClicked() {
        view.goToSettings();
    }

    public void navigationRatingClicked() {
        view.goToRating();
    }

    public void navigationDonateClicked() {
        view.goToDonate();
    }

    public void navigationFeedbackClicked() {
        view.goToFeedback();
    }
}
