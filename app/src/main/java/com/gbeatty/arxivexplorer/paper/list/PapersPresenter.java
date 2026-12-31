package com.gbeatty.arxivexplorer.paper.list;

import com.gbeatty.arxivexplorer.helpers.Helper;
import com.gbeatty.arxivexplorer.helpers.Tags;
import com.gbeatty.arxivexplorer.models.Paper;
import com.gbeatty.arxivexplorer.models.PaperStore;
import com.gbeatty.arxivexplorer.network.ArxivAPI;
import com.gbeatty.arxivexplorer.network.Parser;
import com.gbeatty.arxivexplorer.paper.base.PapersPresenterBase;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Holds the papers of one list. Its state is only touched on the main thread.
 */
public abstract class PapersPresenter extends PapersPresenterBase {

    /**
     * What the row below the last paper shows.
     */
    enum Paging {IDLE, LOADING, ERROR, END}

    private final PapersView view;
    private List<Paper> papers = new ArrayList<>();
    private List<ListRow> rows = new ArrayList<>();
    private boolean loaded = false;
    private boolean loading = false;
    private boolean failed = false;
    private Paging paging = Paging.END;
    private String query;
    private int start;
    private int pageSize;
    /**
     * Goes up with every reload, so late answers to an older request are ignored.
     */
    private int request;

    protected PapersPresenter(PapersView view, SharedPreferencesView sharedPreferencesView) {
        super(sharedPreferencesView);
        this.view = view;
    }

    /**
     * Loads the first page.
     */
    public abstract void getPapers();

    List<ListRow> getRows() {
        return rows;
    }

    Paging getPaging() {
        return paging;
    }

    boolean isLoading() {
        return loading;
    }

    boolean isEmpty() {
        return loaded && papers.isEmpty();
    }

    boolean isFailed() {
        return failed && papers.isEmpty();
    }

    void onBindPaperRowView(Paper paper, PaperRowView paperRowView) {
        paperRowView.setAuthors(paper.getAuthor());
        paperRowView.setPaperCategories(paper.getCategories());
        paperRowView.setPaperID("ID: " + paper.getPaperID());

        if (getSharedPreferenceView().isLastUpdatedDate()) {
            paperRowView.hidePublishedDate();
            paperRowView.showLastUpdatedDate();
            paperRowView.setLastUpdatedDate("Updated: " + Helper.convertDateToLocale(paper.getUpdatedDate()));
        } else {
            paperRowView.hideLastUpdatedDate();
            paperRowView.showPublishedDate();
            paperRowView.setPublishedDate("Submitted: " + Helper.convertDateToLocale(paper.getPublishedDate()));
        }

        paperRowView.setTitle(paper.getTitle());

        if (getSharedPreferenceView().isReadIndicator() && isPaperRead(paper.getPaperID())) {
            paperRowView.setBackgroundColorRead();
        } else {
            paperRowView.setBackgroundColorNotRead();
        }

        paperRowView.hideSummary();
        paperRowView.hideLatexSummary();

        if (getSharedPreferenceView().isShowAbstract()) {
            if (getSharedPreferenceView().isRenderLatex()) {
                paperRowView.showLatexSummary();
                paperRowView.setLatexSummary(Helper.separateFormulas(paper.getSummary()));
            } else {
                paperRowView.showSummary();
                paperRowView.setSummary(Helper.toPlainText(paper.getSummary()));
            }
        }
        updateIcons(paper, paperRowView);
    }

    void paperClicked(Paper paper) {
        PaperStore.get().setRead(paper);
        view.goToPaperDetails(paper, paper.getPaperID());
    }

    void favoriteButtonClicked(Paper paper, PaperRowView paperRowView) {
        toggleFavoritePaper(paper);
        updateIcons(paper, paperRowView);
    }

    void downloadButtonClicked(Paper paper, PaperRowView paperRowView) {
        // The row may show another paper by the time a download ends, so redraw the list.
        viewFile(paper, paperRowView, view::notifyAdapter);
    }

    private void updateIcons(Paper paper, PaperRowView paperRowView) {
        if (isPaperFavorited(paper.getPaperID())) paperRowView.setFavoritedIcon();
        else paperRowView.setNotFavoritedIcon();

        if (isPaperDownloaded(paper.getPaperID())) paperRowView.setDownloadedIcon();
        else paperRowView.setNotDownloadedIcon();
    }

    /**
     * Called when the end of the list comes near.
     */
    void onLoadMore() {
        if (query == null || loading || paging != Paging.IDLE) return;
        loadNextPage();
    }

    void onRetryClicked() {
        if (paging == Paging.ERROR) loadNextPage();
    }

    private void loadNextPage() {
        setPaging(Paging.LOADING);
        int nextStart = start + pageSize;
        ArxivAPI.paginateQuery(query, nextStart, new PapersCallback(request) {
            @Override
            void onPapers(List<Paper> page, String url) {
                start = nextStart;
                papers.addAll(page);
                updateRows();
                setPaging(page.size() < pageSize ? Paging.END : Paging.IDLE);
            }

            @Override
            void onError() {
                setPaging(Paging.ERROR);
            }
        });
    }

    private void setPaging(Paging paging) {
        this.paging = paging;
        view.notifyAdapter();
    }

    /**
     * Starts a first-page request; the returned callback fills the list with its answer.
     */
    protected Callback startLoading() {
        request++;
        int size = getSharedPreferenceView().getMaxResult();
        loading = true;
        failed = false;
        view.setRefreshing(true);
        view.notifyAdapter();

        return new PapersCallback(request) {
            @Override
            void onPapers(List<Paper> page, String url) {
                query = url;
                start = 0;
                pageSize = size;
                paging = page.size() < size ? Paging.END : Paging.IDLE;
                updatePapers(page);
            }

            @Override
            void onError() {
                loading = false;
                failed = true;
                view.setRefreshing(false);
                // A list that already shows papers stays; an empty one explains itself.
                if (papers.isEmpty()) view.notifyAdapter();
                else view.showError();
            }
        };
    }

    protected void updatePapers(List<Paper> papers) {
        this.papers = new ArrayList<>(papers);
        loaded = true;
        loading = false;
        updateRows();
        view.setRefreshing(false);
        view.notifyAdapter();
    }

    private void updateRows() {
        List<ListRow> rows = new ArrayList<>();
        String tag = view.getTag();

        if (papers.isEmpty()) {
            this.rows = rows;
            return;
        }

        if (Tags.FAVORITES_FRAGMENT_TAG.equals(tag) || Tags.DOWNLOADED_FRAGMENT_TAG.equals(tag)) {
            rows.add(ListRow.header("Recently Added"));
            for (Paper paper : papers) rows.add(ListRow.paper(paper));
        } else if (Tags.SEARCH_RESULTS_TAG.equals(tag) || getSharedPreferenceView().isRelevanceDate()) {
            rows.add(ListRow.header("Relevance"));
            for (Paper paper : papers) rows.add(ListRow.paper(paper));
        } else {
            boolean byUpdate = getSharedPreferenceView().isLastUpdatedDate();
            String lastDate = null;
            for (Paper paper : papers) {
                String date = byUpdate ? paper.getUpdatedDate() : paper.getPublishedDate();
                if (rows.isEmpty() || !Objects.equals(date, lastDate)) {
                    rows.add(ListRow.header(Helper.convertDateToLocale(date)));
                    lastDate = date;
                }
                rows.add(ListRow.paper(paper));
            }
        }
        this.rows = rows;
    }

    protected PapersView getView() {
        return view;
    }

    public void onRefresh() {
        getPapers();
    }

    public void navigationRefreshClicked() {
        onRefresh();
        view.scrollToTop();
    }

    /**
     * Reads arXiv's answer in the background and reports it on the main thread.
     */
    private abstract class PapersCallback implements Callback {

        private final int forRequest;

        PapersCallback(int forRequest) {
            this.forRequest = forRequest;
        }

        abstract void onPapers(List<Paper> page, String url);

        abstract void onError();

        @Override
        public void onFailure(Call call, IOException e) {
            finish(this::onError);
        }

        @Override
        public void onResponse(Call call, Response response) {
            try (ResponseBody body = response.body()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
                List<Paper> page = Parser.parse(body.byteStream());
                String url = response.request().url().toString();
                finish(() -> onPapers(page, url));
            } catch (IOException | XmlPullParserException | ParseException e) {
                finish(this::onError);
            }
        }

        private void finish(Runnable result) {
            runOnMainThread(() -> {
                if (forRequest == request) result.run();
            });
        }
    }
}
