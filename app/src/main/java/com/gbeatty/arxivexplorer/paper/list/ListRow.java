package com.gbeatty.arxivexplorer.paper.list;

import com.gbeatty.arxivexplorer.models.Paper;

/**
 * One row of a paper list: either a heading (such as a date) or a paper.
 */
final class ListRow {

    final String header;
    final Paper paper;

    private ListRow(String header, Paper paper) {
        this.header = header;
        this.paper = paper;
    }

    static ListRow header(String text) {
        return new ListRow(text, null);
    }

    static ListRow paper(Paper paper) {
        return new ListRow(null, paper);
    }
}
