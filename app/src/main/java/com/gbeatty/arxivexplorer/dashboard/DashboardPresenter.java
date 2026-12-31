package com.gbeatty.arxivexplorer.dashboard;

import com.gbeatty.arxivexplorer.arxivdata.Categories;
import com.gbeatty.arxivexplorer.models.Category;
import com.gbeatty.arxivexplorer.network.ArxivAPI;
import com.gbeatty.arxivexplorer.paper.list.PapersPresenter;
import com.gbeatty.arxivexplorer.paper.list.PapersView;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;

import java.util.ArrayList;

class DashboardPresenter extends PapersPresenter {

    public DashboardPresenter(PapersView view, SharedPreferencesView sharedPreferencesView) {
        super(view, sharedPreferencesView);
    }

    @Override
    public void getPapers() {
        if (getToggledCategoriesNames().isEmpty()) {
            // arXiv answers a search for nothing with an error.
            updatePapers(new ArrayList<>());
            return;
        }
        ArxivAPI.searchMultipleCategories(
                getToggledCatKeys().toArray(new String[0]),
                getToggledCategoriesNames().toArray(new String[0]),
                getSharedPreferenceView().getSortOrder(),
                getSharedPreferenceView().getSortBy(),
                getSharedPreferenceView().getMaxResult(),
                startLoading());
    }

    private ArrayList<String> getToggledCatKeys() {
        ArrayList<String> catKeys = new ArrayList<>();
        for (Category category : Categories.CATEGORIES) {

            if (category.getSubCategories().length != 0) {
                for (Category c : category.getSubCategories()) {
                    if (c.getCatKey().equals("all")) continue;
                    if (getSharedPreferenceView().isDashboardCategoryChecked(c.getShortName())) {
                        catKeys.add(c.getCatKey());
                    }
                }
            } else {
                if (getSharedPreferenceView().isDashboardCategoryChecked(category.getShortName())) {
                    catKeys.add(category.getCatKey());
                }
            }

        }
        return catKeys;
    }

    private ArrayList<String> getToggledCategoriesNames() {
        ArrayList<String> categoriesNames = new ArrayList<>();
        for (Category category : Categories.CATEGORIES) {

            if (category.getSubCategories().length != 0) {
                for (Category c : category.getSubCategories()) {
                    if (c.getCatKey().equals("all")) continue;
                    if (getSharedPreferenceView().isDashboardCategoryChecked(c.getShortName())) {
                        categoriesNames.add(c.getShortName());
                    }
                }
            } else {
                if (getSharedPreferenceView().isDashboardCategoryChecked(category.getShortName())) {
                    categoriesNames.add(category.getShortName());
                }
            }

        }
        return categoriesNames;
    }
}
