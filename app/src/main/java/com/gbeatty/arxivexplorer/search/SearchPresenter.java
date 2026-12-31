package com.gbeatty.arxivexplorer.search;

import com.gbeatty.arxivexplorer.network.ArxivAPI;
import com.gbeatty.arxivexplorer.paper.list.PapersPresenter;
import com.gbeatty.arxivexplorer.paper.list.PapersView;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;

class SearchPresenter extends PapersPresenter {

    private final String searchQuery;

    public SearchPresenter(PapersView view, SharedPreferencesView sharedPreferencesView, String searchQuery) {
        super(view, sharedPreferencesView);
        this.searchQuery = searchQuery;
    }

    @Override
    public void getPapers() {
        ArxivAPI.searchAll(searchQuery,
                getSharedPreferenceView().getSortOrder(),
                "relevance",
                getSharedPreferenceView().getMaxResult(),
                startLoading());
    }
}
