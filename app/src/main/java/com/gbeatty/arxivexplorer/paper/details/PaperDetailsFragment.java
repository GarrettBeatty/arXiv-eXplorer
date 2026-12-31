package com.gbeatty.arxivexplorer.paper.details;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.gbeatty.arxivexplorer.R;
import com.gbeatty.arxivexplorer.base.BaseFragment;
import com.gbeatty.arxivexplorer.models.Paper;
import com.gbeatty.arxivexplorer.paper.base.PdfUi;

import java.io.File;

import katex.hourglass.in.mathlib.MathView;

public class PaperDetailsFragment extends BaseFragment implements PaperDetailsView {

    private static final String PAPER_KEY = "paperkey";
    private TextView paperTitle;
    private TextView paperSummary;
    private MathView paperSummaryLatex;
    private TextView paperAuthors;
    private TextView paperUpdated;
    private TextView paperPublished;
    private TextView paperCategories;
    private TextView paperID;

    private PaperDetailsPresenter presenter;
    private MenuItem favoritePaper;
    private MenuItem downloadedPaper;
    private MenuItem deletePaper;
    private final PdfUi pdfUi = new PdfUi();

    public PaperDetailsFragment() {
        // Required empty public constructor
    }

    public static PaperDetailsFragment newInstance(Paper paper) {
        PaperDetailsFragment fragment = new PaperDetailsFragment();
        Bundle args = new Bundle();
        args.putSerializable(PAPER_KEY, paper);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Paper paper = (Paper) getArguments().getSerializable(PAPER_KEY);
        presenter = new PaperDetailsPresenter(this, this, paper);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View rootView = inflater.inflate(R.layout.fragment_paper_detail, container, false);
        paperTitle = rootView.findViewById(R.id.paper_title);
        paperSummary = rootView.findViewById(R.id.paper_summary);
        paperSummaryLatex = rootView.findViewById(R.id.paper_summary_latex);
        paperAuthors = rootView.findViewById(R.id.paper_authors);
        paperAuthors.setMaxLines(Integer.MAX_VALUE);
        paperUpdated = rootView.findViewById(R.id.paper_updated_date);
        paperPublished = rootView.findViewById(R.id.paper_published_date);
        paperCategories = rootView.findViewById(R.id.paper_categories);
        paperID = rootView.findViewById(R.id.paper_id);

        presenter.initializeMainContent();
        return rootView;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_paper_details, menu);
        favoritePaper = menu.findItem(R.id.menu_favorite_paper);
        downloadedPaper = menu.findItem(R.id.menu_download_paper);
        deletePaper = menu.findItem(R.id.menu_delete_paper);
        presenter.updateMenuItems();
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_favorite_paper) {
            presenter.navigationFavoritePaperClicked();
            return true;
        } else if (id == R.id.menu_download_paper) {
            presenter.navigationDownloadPaperClicked();
            return true;
        } else if (id == R.id.menu_share_paper) {
            presenter.navigationSharePaperClicked();
            return true;
        } else if (id == R.id.menu_delete_paper) {
            presenter.navigationDeletePaperClicked();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void setTitle(String title) {
        paperTitle.setText(title);
    }

    @Override
    public void setAuthors(String authorsString) {
        paperAuthors.setText(authorsString);
    }

    @Override
    public void setPublishedDate(String published) {
        paperPublished.setText(published);
    }

    @Override
    public void setLastUpdatedDate(String updatedDate) {
        paperUpdated.setText(updatedDate);
    }

    @Override
    public void setFavoritedIcon() {
        if (favoritePaper != null) favoritePaper.setIcon(R.drawable.ic_favorite_black_24dp);
    }

    @Override
    public void setNotFavoritedIcon() {
        if (favoritePaper != null) favoritePaper.setIcon(R.drawable.ic_favorite_border_black_24dp);
    }

    @Override
    public void setPaperCategories(String categories) {
        paperCategories.setText(categories);
    }

    @Override
    public void hideLatexSummary() {
        paperSummaryLatex.setVisibility(View.GONE);
    }

    @Override
    public void showLatexSummary() {
        paperSummaryLatex.setVisibility(View.VISIBLE);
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
    public void setSummary(String summary) {
        paperSummary.setText(summary);
    }

    @Override
    public void setLatexSummary(String summary) {
        paperSummaryLatex.setDisplayText(summary);
    }

    @Override
    public File getFilesDir() {
        return requireContext().getFilesDir();
    }

    @Override
    public void viewDownloadedPaper(File downloadedFile) {
        pdfUi.openPdf(getActivity(), downloadedFile);
    }

    @Override
    public void showLoading() {
        pdfUi.showLoading(requireContext());
    }

    @Override
    public void dismissLoading() {
        pdfUi.dismissLoading();
    }

    @Override
    public void errorLoading() {
        pdfUi.showDownloadError(getContext());
    }

    @Override
    public void setDownloadedIcon() {
        if (downloadedPaper != null) downloadedPaper.setIcon(R.drawable.ic_remove_red_eye_black_24dp);
    }

    @Override
    public void setNotDownloadedIcon() {
        if (downloadedPaper != null) downloadedPaper.setIcon(R.drawable.ic_file_download_black_24dp);
    }

    @Override
    public void showDeletePaperIcon() {
        if (deletePaper != null) deletePaper.setVisible(true);
    }

    @Override
    public void hideDeletePaperIcon() {
        if (deletePaper != null) deletePaper.setVisible(false);
    }

    @Override
    public void showDeleteSuccessfulToast() {
        Toast.makeText(getContext(), "Paper Deleted from Downloads", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void sharePaperURL(String text) {
        Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
        sharingIntent.setType("text/plain");
        sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(sharingIntent, "Share via"));
    }
}
