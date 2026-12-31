package com.gbeatty.arxivexplorer.paper.list;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.gbeatty.arxivexplorer.R;
import com.gbeatty.arxivexplorer.models.Paper;
import com.gbeatty.arxivexplorer.paper.base.PdfUi;

import java.io.File;

import katex.hourglass.in.mathlib.MathView;

/**
 * Headings and papers, plus a last row while more papers load or after that failed.
 */
public class PapersListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_PAPER = 1;
    private static final int TYPE_PAGING = 2;

    private final PapersPresenter presenter;
    private final PdfUi pdfUi = new PdfUi();

    PapersListAdapter(PapersPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == presenter.getRows().size()) return TYPE_PAGING;
        return presenter.getRows().get(position).paper == null ? TYPE_HEADER : TYPE_PAPER;
    }

    @Override
    public int getItemCount() {
        boolean pagingRow = presenter.getPaging() == PapersPresenter.Paging.LOADING
                || presenter.getPaging() == PapersPresenter.Paging.ERROR;
        return presenter.getRows().size() + (pagingRow ? 1 : 0);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case TYPE_HEADER:
                return new HeaderViewHolder(inflater.inflate(R.layout.date_header, parent, false));
            case TYPE_PAGING:
                return new PagingViewHolder(inflater.inflate(R.layout.paging_row, parent, false));
            default:
                return new PaperViewHolder(inflater.inflate(R.layout.paper_view, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof PagingViewHolder) {
            ((PagingViewHolder) holder).bind();
        } else if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).title.setText(presenter.getRows().get(position).header);
        } else {
            PaperViewHolder paperHolder = (PaperViewHolder) holder;
            paperHolder.paper = presenter.getRows().get(position).paper;
            presenter.onBindPaperRowView(paperHolder.paper, paperHolder);
        }
    }

    private static class HeaderViewHolder extends RecyclerView.ViewHolder {

        final TextView title;

        HeaderViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.paper_date_header);
        }
    }

    private class PagingViewHolder extends RecyclerView.ViewHolder {

        private final View progress;
        private final View retry;

        PagingViewHolder(View itemView) {
            super(itemView);
            progress = itemView.findViewById(R.id.paging_progress);
            retry = itemView.findViewById(R.id.paging_retry);
            retry.setOnClickListener(view -> presenter.onRetryClicked());
        }

        void bind() {
            boolean error = presenter.getPaging() == PapersPresenter.Paging.ERROR;
            progress.setVisibility(error ? View.GONE : View.VISIBLE);
            retry.setVisibility(error ? View.VISIBLE : View.GONE);
        }
    }

    private class PaperViewHolder extends RecyclerView.ViewHolder implements PaperRowView {

        private final TextView paperTitle;
        private final TextView paperID;
        private final TextView paperAuthors;
        private final TextView paperPublished;
        private final TextView paperUpdated;
        private final TextView paperCategories;
        private final ImageButton favoritePaper;
        private final ImageButton downloadPaper;
        private final TextView paperSummary;
        private final MathView paperSummaryLatex;
        Paper paper;

        PaperViewHolder(View itemView) {
            super(itemView);
            paperTitle = itemView.findViewById(R.id.paper_title);
            paperID = itemView.findViewById(R.id.paper_id);
            paperAuthors = itemView.findViewById(R.id.paper_authors);
            paperPublished = itemView.findViewById(R.id.paper_published_date);
            paperUpdated = itemView.findViewById(R.id.paper_updated_date);
            paperCategories = itemView.findViewById(R.id.paper_categories);
            favoritePaper = itemView.findViewById(R.id.button_favorite_paper);
            downloadPaper = itemView.findViewById(R.id.button_download_paper);
            paperSummary = itemView.findViewById(R.id.paper_summary);
            paperSummaryLatex = itemView.findViewById(R.id.paper_summary_latex);

            itemView.setOnClickListener(view -> presenter.paperClicked(paper));
            favoritePaper.setOnClickListener(view -> presenter.favoriteButtonClicked(paper, this));
            downloadPaper.setOnClickListener(view -> presenter.downloadButtonClicked(paper, this));
        }

        @Override
        public void viewDownloadedPaper(File downloadedFile) {
            pdfUi.openPdf(itemView.getContext(), downloadedFile);
        }

        @Override
        public void setTitle(String title) {
            paperTitle.setText(title);
        }

        @Override
        public void setSummary(String summary) {
            paperSummary.setText(summary);
        }

        @Override
        public void setLatexSummary(String summary) {
            paperSummaryLatex.setDisplayText(summary);
        }

        @Override
        public void setAuthors(String authors) {
            paperAuthors.setText(authors);
        }

        @Override
        public void setPublishedDate(String publishedDate) {
            paperPublished.setText(publishedDate);
        }

        @Override
        public void setLastUpdatedDate(String updatedDate) {
            paperUpdated.setText(updatedDate);
        }

        @Override
        public void setFavoritedIcon() {
            favoritePaper.setBackgroundResource(R.drawable.ic_favorite_black_24dp);
        }

        @Override
        public void setNotFavoritedIcon() {
            favoritePaper.setBackgroundResource(R.drawable.ic_favorite_border_black_24dp);
        }

        @Override
        public void setPaperCategories(String categories) {
            paperCategories.setText(categories);
        }

        @Override
        public void hideSummary() {
            paperSummary.setVisibility(View.GONE);
        }

        @Override
        public void showSummary() {
            paperSummary.setVisibility(View.VISIBLE);
        }

        @Override
        public void setPaperID(String id) {
            paperID.setText(id);
        }

        @Override
        public void setDownloadedIcon() {
            downloadPaper.setBackgroundResource(R.drawable.ic_remove_red_eye_black_24dp);
        }

        @Override
        public void setNotDownloadedIcon() {
            downloadPaper.setBackgroundResource(R.drawable.ic_file_download_black_24dp);
        }

        @Override
        public File getFilesDir() {
            return itemView.getContext().getFilesDir();
        }

        @Override
        public void showLoading() {
            pdfUi.showLoading(itemView.getContext());
        }

        @Override
        public void errorLoading() {
            pdfUi.showDownloadError(itemView.getContext());
        }

        @Override
        public void dismissLoading() {
            pdfUi.dismissLoading();
        }

        @Override
        public void hidePublishedDate() {
            paperPublished.setVisibility(View.GONE);
        }

        @Override
        public void showLastUpdatedDate() {
            paperUpdated.setVisibility(View.VISIBLE);
        }

        @Override
        public void hideLastUpdatedDate() {
            paperUpdated.setVisibility(View.GONE);
        }

        @Override
        public void showPublishedDate() {
            paperPublished.setVisibility(View.VISIBLE);
        }

        @Override
        public void setBackgroundColorRead() {
            itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.readBackground));
        }

        @Override
        public void setBackgroundColorNotRead() {
            itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.cardBackground));
        }

        @Override
        public void hideLatexSummary() {
            paperSummaryLatex.setVisibility(View.GONE);
        }

        @Override
        public void showLatexSummary() {
            paperSummaryLatex.setVisibility(View.VISIBLE);
        }
    }
}
