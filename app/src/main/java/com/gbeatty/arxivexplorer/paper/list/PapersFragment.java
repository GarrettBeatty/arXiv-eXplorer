package com.gbeatty.arxivexplorer.paper.list;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.gbeatty.arxivexplorer.R;
import com.gbeatty.arxivexplorer.base.BaseFragment;
import com.gbeatty.arxivexplorer.models.Paper;
import com.gbeatty.arxivexplorer.paper.details.PaperDetailsFragment;

public abstract class PapersFragment extends BaseFragment implements PapersView {

    /**
     * Start loading the next page when this many rows or fewer are left below the screen.
     */
    private static final int LOAD_MORE_THRESHOLD = 9;

    private RecyclerView papersRecyclerView;
    private TextView emptyView;
    private PapersPresenter presenter;
    private PapersListAdapter papersListAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        presenter = getPresenter();
        presenter.getPapers();
        setHasOptionsMenu(true);
    }

    public abstract PapersPresenter getPresenter();

    protected abstract boolean isPaginate();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_papers, container, false);
        papersRecyclerView = rootView.findViewById(R.id.papers_recycler_view);
        emptyView = rootView.findViewById(R.id.empty_view);
        swipeRefreshLayout = rootView.findViewById(R.id.swiperefresh);

        papersListAdapter = new PapersListAdapter(presenter);
        papersRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        papersRecyclerView.setAdapter(papersListAdapter);
        papersRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                loadMoreIfNeeded();
            }
        });

        emptyView.setOnClickListener(view -> presenter.onRefresh());
        swipeRefreshLayout.setOnRefreshListener(() -> presenter.onRefresh());
        swipeRefreshLayout.setRefreshing(presenter.isLoading());

        notifyAdapter();
        return rootView;
    }

    @Override
    public void onDestroyView() {
        papersRecyclerView = null;
        emptyView = null;
        swipeRefreshLayout = null;
        papersListAdapter = null;
        super.onDestroyView();
    }

    private void loadMoreIfNeeded() {
        if (!isPaginate() || papersRecyclerView == null) return;
        LinearLayoutManager manager = (LinearLayoutManager) papersRecyclerView.getLayoutManager();
        int lastVisible = manager.findLastVisibleItemPosition();
        if (lastVisible != RecyclerView.NO_POSITION
                && lastVisible >= papersListAdapter.getItemCount() - 1 - LOAD_MORE_THRESHOLD) {
            // Not during a scroll callback: loading adds a row, which RecyclerView forbids there.
            papersRecyclerView.post(presenter::onLoadMore);
        }
    }

    @Override
    public void goToPaperDetails(Paper paper, String tag) {
        showFragment(R.id.content, PaperDetailsFragment.newInstance(paper), tag);
    }

    @Override
    public void notifyAdapter() {
        if (papersListAdapter == null) return;
        boolean failed = presenter.isFailed();
        boolean empty = failed || presenter.isEmpty() && !presenter.isLoading();
        emptyView.setText(failed ? R.string.error_loading_retry : R.string.no_papers_to_display);
        emptyView.setClickable(failed);
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        papersRecyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        papersListAdapter.notifyDataSetChanged();
        // A short first page may not fill the screen, and then nobody scrolls.
        papersRecyclerView.post(this::loadMoreIfNeeded);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_paper_list, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_refresh) {
            presenter.navigationRefreshClicked();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void setRefreshing(boolean b) {
        if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(b);
    }

    @Override
    public void scrollToTop() {
        if (papersRecyclerView != null) papersRecyclerView.scrollToPosition(0);
    }
}
