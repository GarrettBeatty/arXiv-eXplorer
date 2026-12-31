package com.gbeatty.arxivexplorer.downloaded;

import com.gbeatty.arxivexplorer.models.PaperStore;
import com.gbeatty.arxivexplorer.paper.list.PapersPresenter;
import com.gbeatty.arxivexplorer.paper.list.PapersView;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;

class DownloadedPresenter extends PapersPresenter {

    public DownloadedPresenter(PapersView view, SharedPreferencesView sharedPreferencesView) {
        super(view, sharedPreferencesView);
    }

    @Override
    public void getPapers() {
        updatePapers(PaperStore.get().getDownloaded());
    }
}
