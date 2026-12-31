package com.gbeatty.arxivexplorer.paper.list;

import com.gbeatty.arxivexplorer.models.Paper;

public interface PapersView {

    void goToPaperDetails(Paper paper, String tag);

    /**
     * Redraws the list from the presenter's current state.
     */
    void notifyAdapter();

    void setRefreshing(boolean b);

    void scrollToTop();

    void showError();

    String getTag();

}
