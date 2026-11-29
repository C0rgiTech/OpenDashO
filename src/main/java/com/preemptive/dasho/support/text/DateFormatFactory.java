package com.preemptive.dasho.support.text;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class DateFormatFactory {
    public static DateFormat createDateTimeFormat(int param0, int param1) {
        String v2 = DateFormatFactory.getDatePattern(param0) + " " + DateFormatFactory.getTimePattern(param1);
        return new SimpleDateFormat(v2, Locale.US);
    }

    private static String getDatePattern(int param0) {
        switch (param0) {
            case 2: {
                return "MMM d, yyyy";
            }
            case 0: {
                return "EEEE, MMMM d, yyyy";
            }
            case 3: {
                return "M/d/yy";
            }
            case 1: {
                return "MMMM d, yyyy";
            }
        }
        throw new IllegalArgumentException("Unknown DateFormat style: " + param0);
    }

    private static String getTimePattern(int param0) {
        switch (param0) {
            case 0:
            case 1: {
                return "h:mm:ss a z";
            }
            case 2: {
                return "h:mm:ss a";
            }
            default: {
                throw new IllegalArgumentException("Unknown DateFormat style: " + param0);
            }
            case 3:
        }
        return "h:mm a";
    }
}
