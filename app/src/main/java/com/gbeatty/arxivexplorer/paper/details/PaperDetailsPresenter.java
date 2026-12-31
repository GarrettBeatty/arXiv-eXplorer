package com.gbeatty.arxivexplorer.paper.details;

import com.gbeatty.arxivexplorer.helpers.Helper;
import com.gbeatty.arxivexplorer.helpers.PaperFiles;
import com.gbeatty.arxivexplorer.models.Paper;
import com.gbeatty.arxivexplorer.models.PaperStore;
import com.gbeatty.arxivexplorer.paper.base.PapersPresenterBase;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;

public class PaperDetailsPresenter extends PapersPresenterBase {

    private final PaperDetailsView view;
    private final Paper paper;

    PaperDetailsPresenter(PaperDetailsView view, SharedPreferencesView sharedPreferencesView, Paper paper) {
        super(sharedPreferencesView);
        this.view = view;
        this.paper = paper;
    }

    void initializeMainContent() {
        view.setTitle(paper.getTitle());
        view.setAuthors(paper.getAuthor());
        view.setPaperID("ID: " + paper.getPaperID());
        view.setLastUpdatedDate("Updated: " + Helper.convertDateToLocale(paper.getUpdatedDate()));
        view.setPublishedDate("Submitted: " + Helper.convertDateToLocale(paper.getPublishedDate()));
        view.setPaperCategories(paper.getCategories());

        if (getSharedPreferenceView().isRenderLatex()) {
            view.hideSummary();
            view.showLatexSummary();
            view.setLatexSummary(Helper.separateFormulas(paper.getSummary()));
        } else {
            view.hideLatexSummary();
            view.showSummary();
            view.setSummary(Helper.toPlainText(paper.getSummary()));
        }
    }

    void updateMenuItems() {
        if (isPaperFavorited(paper.getPaperID())) {
            view.setFavoritedIcon();
        } else {
            view.setNotFavoritedIcon();
        }

        if (isPaperDownloaded(paper.getPaperID())) {
            view.setDownloadedIcon();
            view.showDeletePaperIcon();
        } else {
            view.setNotDownloadedIcon();
            view.hideDeletePaperIcon();
        }
    }

    void navigationFavoritePaperClicked() {
        toggleFavoritePaper(paper);
        updateMenuItems();
    }

    void navigationDeletePaperClicked() {
        PaperFiles.delete(view.getFilesDir(), paper.getPaperID());
        PaperStore.get().setDownloaded(paper, false);
        updateMenuItems();
        view.showDeleteSuccessfulToast();
    }

    void navigationDownloadPaperClicked() {
        viewFile(paper, view, this::updateMenuItems);
    }

    void navigationSharePaperClicked() {
        view.sharePaperURL(paper.getPaperURL());
    }
}
