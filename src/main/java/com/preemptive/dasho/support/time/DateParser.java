package com.preemptive.dasho.support.time;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateParser {
    private static final TimeZone timeZone = TimeZone.getTimeZone("GMT");
    public static final String[] patterns;
    private static final ThreadLocal<DateParser> formats;
    public final SimpleDateFormat[] parsers = new SimpleDateFormat[patterns.length];

    public static long parseMillis(String param0) {
        return formats.get().parse(param0);
    }

    private final long parse(String param1) {
        int v82 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                try {
                    Date v3 = (Date)this.parsers[v82].parseObject(param1);
                    return v3.getTime();
                }
                catch (Exception exception) {
                    ++v82;
                }
            }
            if (v82 >= this.parsers.length) break;
            if (this.parsers[v82] != null) continue;
            this.parsers[v82] = new SimpleDateFormat(patterns[v82], Locale.US);
            this.parsers[v82].setTimeZone(timeZone);
        }
        if (!param1.endsWith(" GMT")) return -1L;
        SimpleDateFormat[] v3 = this.parsers;
        int v4 = v3.length;
        int v5 = 0;
        while (v5 < v4) {
            SimpleDateFormat v6 = v3[v5];
            try {
                Date v7 = (Date)v6.parseObject(param1);
                return v7.getTime();
            }
            catch (Exception exception) {
                ++v5;
            }
        }
        return -1L;
    }

    static {
        timeZone.setID("GMT");
        patterns = new String[]{"EEE, dd MMM yyyy HH:mm:ss zzz", "EEE, dd-MMM-yy HH:mm:ss", "EEE MMM dd HH:mm:ss yyyy", "EEE, dd MMM yyyy HH:mm:ss", "EEE dd MMM yyyy HH:mm:ss zzz", "EEE dd MMM yyyy HH:mm:ss", "EEE MMM dd yyyy HH:mm:ss zzz", "EEE MMM dd yyyy HH:mm:ss", "EEE MMM-dd-yyyy HH:mm:ss zzz", "EEE MMM-dd-yyyy HH:mm:ss", "dd MMM yyyy HH:mm:ss zzz", "dd MMM yyyy HH:mm:ss", "dd-MMM-yy HH:mm:ss zzz", "dd-MMM-yy HH:mm:ss", "MMM dd HH:mm:ss yyyy zzz", "MMM dd HH:mm:ss yyyy", "EEE MMM dd HH:mm:ss yyyy zzz", "EEE, MMM dd HH:mm:ss yyyy zzz", "EEE, MMM dd HH:mm:ss yyyy", "EEE, dd-MMM-yy HH:mm:ss zzz", "EEE dd-MMM-yy HH:mm:ss zzz", "EEE dd-MMM-yy HH:mm:ss"};
        formats = new ThreadLocal<DateParser>(){

            @Override
            public DateParser initialValue() {
                return new DateParser();
            }
        };
    }
}
