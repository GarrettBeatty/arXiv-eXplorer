package com.gbeatty.arxivexplorer.paper.base;

import android.os.Handler;
import android.os.Looper;

import com.gbeatty.arxivexplorer.base.BasePresenter;
import com.gbeatty.arxivexplorer.helpers.PaperFiles;
import com.gbeatty.arxivexplorer.models.Paper;
import com.gbeatty.arxivexplorer.models.PaperStore;
import com.gbeatty.arxivexplorer.network.ArxivAPI;
import com.gbeatty.arxivexplorer.settings.SharedPreferencesView;

import java.io.File;
import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.BufferedSink;
import okio.Okio;

public class PapersPresenterBase extends BasePresenter {

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    protected PapersPresenterBase(SharedPreferencesView sharedPreferencesView) {
        super(sharedPreferencesView);
    }

    protected static void runOnMainThread(Runnable runnable) {
        MAIN_THREAD.post(runnable);
    }

    /**
     * Opens the paper's PDF, downloading it first if needed.
     *
     * @param onDownloaded called on the main thread once the paper counts as downloaded
     */
    protected void viewFile(Paper paper, PapersViewBase view, Runnable onDownloaded) {
        File downloaded = PaperFiles.find(view.getFilesDir(), paper.getPaperID());
        if (downloaded != null) {
            PaperStore.get().setDownloaded(paper, true);
            onDownloaded.run();
            view.viewDownloadedPaper(downloaded);
        } else if (paper.getPDFURL() == null) {
            view.errorLoading();
        } else {
            downloadPDFandView(paper, view, onDownloaded);
        }
    }

    private void downloadPDFandView(Paper paper, PapersViewBase view, Runnable onDownloaded) {
        view.showLoading();
        File file = PaperFiles.pdfFile(view.getFilesDir(), paper.getPaperID());

        ArxivAPI.downloadFileFromURL(paper.getPDFURL(), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnMainThread(() -> {
                    view.dismissLoading();
                    view.errorLoading();
                });
            }

            @Override
            public void onResponse(Call call, Response response) {
                try {
                    saveResponse(response, file);
                } catch (IOException e) {
                    onFailure(call, e);
                    return;
                }
                runOnMainThread(() -> {
                    view.dismissLoading();
                    PaperStore.get().setDownloaded(paper, true);
                    onDownloaded.run();
                    view.viewDownloadedPaper(file);
                });
            }
        });
    }

    /**
     * Writes to a temporary file first, so a broken download never looks like a finished one.
     */
    private static void saveResponse(Response response, File file) throws IOException {
        File folder = file.getParentFile();
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Cannot create " + folder);
        File partial = File.createTempFile("download", ".part", folder);
        try (ResponseBody body = response.body()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            try (BufferedSink sink = Okio.buffer(Okio.sink(partial))) {
                sink.writeAll(body.source());
            }
            if (partial.length() == 0) throw new IOException("Empty file");
            if (!partial.renameTo(file)) throw new IOException("Cannot save " + file);
        } finally {
            partial.delete();
        }
    }

    protected boolean isPaperFavorited(String paperID) {
        return PaperStore.get().isFavorited(paperID);
    }

    protected boolean isPaperRead(String paperID) {
        return PaperStore.get().isRead(paperID);
    }

    protected boolean isPaperDownloaded(String paperID) {
        return PaperStore.get().isDownloaded(paperID);
    }

    protected void toggleFavoritePaper(Paper paper) {
        PaperStore.get().setFavorited(paper, !isPaperFavorited(paper.getPaperID()));
    }
}
