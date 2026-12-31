package com.gbeatty.arxivexplorer.browse;

import com.gbeatty.arxivexplorer.network.ArxivAPI;
import com.gbeatty.arxivexplorer.paper.list.PapersPresenter;
import com.gbeatty.arxivexplorer.paper.list.PapersView;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;

class BrowsePresenter extends PapersPresenter {

    private final String catKey;
    private final String shortName;

    public BrowsePresenter(PapersView view, SharedPreferencesView sharedPreferencesView, String catKey, String shortName) {
        super(view, sharedPreferencesView);
        this.catKey = catKey;
        this.shortName = shortName;
    }

    @Override
    public void getPapers() {
        ArxivAPI.searchPapersFromCategory(catKey, shortName,
                getSharedPreferenceView().getSortOrder(),
                getSharedPreferenceView().getSortBy(),
                getSharedPreferenceView().getMaxResult(),
                startLoading());
    }
}
