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
}
