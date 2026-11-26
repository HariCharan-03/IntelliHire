package com.intellihire.util;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/**
 * Date and timestamp formatting utility.
 */
public class DateUtil {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public static synchronized String formatDate(Date date) {
        if (date == null) return "N/A";
        return DATE_FORMAT.format(date);
    }

    public static synchronized String formatTimestamp(Timestamp ts) {
        if (ts == null) return "N/A";
        return DATETIME_FORMAT.format(ts);
    }
}
