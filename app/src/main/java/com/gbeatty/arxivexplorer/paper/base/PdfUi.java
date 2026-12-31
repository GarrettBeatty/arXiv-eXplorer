package com.gbeatty.arxivexplorer.paper.base;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.gbeatty.arxivexplorer.BuildConfig;
import com.gbeatty.arxivexplorer.R;

import java.io.File;

/**
 * The download dialog and the "Open With" chooser, shared by the paper list and the paper page.
 */
public final class PdfUi {

    private ProgressDialog progressDialog;

    public void showLoading(Context context) {
        progressDialog = new ProgressDialog(context);
        progressDialog.setTitle(R.string.downloading_pdf);
        progressDialog.setMessage(context.getString(R.string.downloading));
        progressDialog.setCancelable(false);
        progressDialog.show();
    }

    public void dismissLoading() {
        // The window is gone if the screen was closed during the download.
        if (progressDialog != null && progressDialog.getWindow() != null
                && progressDialog.getWindow().getDecorView().isAttachedToWindow()) {
            progressDialog.dismiss();
        }
        progressDialog = null;
    }

    public void showDownloadError(Context context) {
        if (context == null) return;
        Toast.makeText(context, R.string.error_downloading, Toast.LENGTH_SHORT).show();
    }

    public void openPdf(Context context, File file) {
        if (context == null) return;
        Uri uri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", file);
        Intent view = new Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/pdf")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            context.startActivity(Intent.createChooser(view, context.getString(R.string.open_with)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.no_pdf_viewer, Toast.LENGTH_SHORT).show();
        }
    }
}
