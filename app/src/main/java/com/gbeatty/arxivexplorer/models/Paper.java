package com.gbeatty.arxivexplorer.models;

import java.io.Serializable;

/**
 * One arXiv paper. Whether it is a favorite, downloaded or read is kept in {@link PaperStore}.
 */
public class Paper implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String title;
    private final String summary;
    private final String updatedDate;
    private final String publishedDate;
    private final String paperID;
    private final String pdfURL;
    private final String author;
    private final String categories;
    private final String paperURL;

    public Paper(String title,
                 String author,
                 String summary,
                 String updatedDate,
                 String publishedDate,
                 String paperID,
                 String pdfURL,
                 String categories,
                 String paperURL) {
        this.title = title;
        this.author = author;
        this.summary = summary;
        this.updatedDate = updatedDate;
        this.publishedDate = publishedDate;
        this.paperID = paperID;
        this.pdfURL = pdfURL;
        this.categories = categories;
        this.paperURL = paperURL;
    }

    public String getTitle() {
        return title;
    }

    public String getPublishedDate() {
        return publishedDate;
    }

    public String getPaperID() {
        return paperID;
    }

    public String getSummary() {
        return summary;
    }

    public String getPDFURL() {
        return pdfURL;
    }

    public String getAuthor() {
        return author;
    }

    public String getUpdatedDate() {
        return updatedDate;
    }

    public String getCategories() {
        return categories;
    }

    public String getPaperURL() {
        return paperURL;
    }
}
