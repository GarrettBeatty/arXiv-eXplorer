package com.gbeatty.arxivexplorer.helpers;

import java.io.File;

/**
 * The downloaded PDFs, kept in the app's private "papers" folder.
 */
public final class PaperFiles {

    private PaperFiles() {
    }

    /**
     * Where the PDF of this paper belongs, whether or not it is there yet.
     */
    public static File pdfFile(File filesDir, String paperID) {
        return new File(folder(filesDir), paperID + ".pdf");
    }

    /**
     * The downloaded PDF, or null if there is none.
     */
    public static File find(File filesDir, String paperID) {
        File pdf = pdfFile(filesDir, paperID);
        // Older versions left an empty file behind when a download failed.
        if (pdf.length() > 0) return pdf;

        // Versions before 4.0.9 saved papers without ".pdf", which some PDF viewers refuse.
        File oldName = new File(folder(filesDir), paperID);
        if (oldName.isFile() && oldName.length() > 0) {
            return oldName.renameTo(pdf) ? pdf : oldName;
        }
        return null;
    }

    public static void delete(File filesDir, String paperID) {
        pdfFile(filesDir, paperID).delete();
        new File(folder(filesDir), paperID).delete();
    }

    public static void deleteAll(File filesDir) {
        File[] files = folder(filesDir).listFiles();
        if (files == null) return;
        for (File file : files) file.delete();
    }

    private static File folder(File filesDir) {
        return new File(filesDir, "papers");
    }
}
