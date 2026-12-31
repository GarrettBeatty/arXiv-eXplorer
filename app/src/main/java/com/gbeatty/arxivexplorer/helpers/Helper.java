package com.gbeatty.arxivexplorer.helpers;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class Helper {

    public static String convertDateToLocale(String dateStr) {
        if (dateStr == null) return "";
        try {
            return DateFormat.getDateInstance(DateFormat.SHORT)
                    .format(new SimpleDateFormat("MM.dd.yyyy", Locale.getDefault()).parse(dateStr));
        } catch (ParseException e) {
            return "";
        }
    }

    /**
     * The parser stores abstracts ready for HTML. This is for places that show plain text.
     */
    public static String toPlainText(String summary) {
        return summary == null ? "" : summary.replace("&lt;", "<").replace("&gt;", ">");
    }

    /**
     * Authors write formulas right after each other, as in "$a$$b$". There "$$" ends one formula
     * and starts the next, but the math renderer takes it for a formula on a line of its own.
     * An invisible space in between prevents that.
     */
    public static String separateFormulas(String text) {
        if (text == null) return "";
        StringBuilder result = new StringBuilder();
        boolean inFormula = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean isDouble = text.startsWith("$$", i);
            if (c == '\\' && i + 1 < text.length()) {
                // An escaped character, such as a literal dollar sign.
                result.append(c).append(text.charAt(++i));
            } else if (isDouble && inFormula) {
                result.append("$\u200B$");
                i++;
            } else if (isDouble) {
                int end = text.indexOf("$$", i + 2);
                if (end == -1) return result.append(text.substring(i)).toString();
                result.append(text, i, end + 2);
                i = end + 1;
            } else {
                if (c == '$') inFormula = !inFormula;
                result.append(c);
            }
        }
        return result.toString();
    }
}
