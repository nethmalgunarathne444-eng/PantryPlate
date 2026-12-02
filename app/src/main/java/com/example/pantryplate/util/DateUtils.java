package com.example.pantryplate.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Date formatting and arithmetic helpers using ISO-8601 yyyy-MM-dd strings for Room storage.
 */
public final class DateUtils {

    private static final String ISO_PATTERN = "yyyy-MM-dd";
    private static final String DISPLAY_PATTERN = "EEE, d MMM yyyy";
    private static final String SHORT_PATTERN = "EEE d";

    private DateUtils() {
    }

    public static String todayIso() {
        return formatIso(new Date());
    }

    public static String formatIso(Date date) {
        return new SimpleDateFormat(ISO_PATTERN, Locale.US).format(date);
    }

    public static Date parseIso(String isoDate) {
        try {
            Date parsed = new SimpleDateFormat(ISO_PATTERN, Locale.US).parse(isoDate);
            return parsed != null ? parsed : new Date();
        } catch (ParseException e) {
            return new Date();
        }
    }

    public static String shiftDays(String isoDate, int deltaDays) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(parseIso(isoDate));
        cal.add(Calendar.DAY_OF_MONTH, deltaDays);
        return formatIso(cal.getTime());
    }

    public static String formatDisplay(String isoDate) {
        String today = todayIso();
        String yesterday = shiftDays(today, -1);
        String formatted = new SimpleDateFormat(DISPLAY_PATTERN, Locale.getDefault())
                .format(parseIso(isoDate));
        if (isoDate.equals(today)) {
            return "Today · " + formatted;
        }
        if (isoDate.equals(yesterday)) {
            return "Yesterday · " + formatted;
        }
        return formatted;
    }

    public static String formatShortDay(String isoDate) {
        return new SimpleDateFormat(SHORT_PATTERN, Locale.getDefault())
                .format(parseIso(isoDate));
    }
}
