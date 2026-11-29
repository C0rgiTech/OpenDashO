package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.text.StringCache;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class HttpDateFormatter {
    private static final TimeZone GMT_ZONE = TimeZone.getTimeZone("GMT");
    public static final String[] DAY_NAMES;
    public static final String[] MONTH_NAMES;
    private static final ThreadLocal<HttpDateFormatter> THREAD_LOCAL;
    public static final String GMT_SUFFIX;
    private final StringBuilder buffer = new StringBuilder(32);
    private final GregorianCalendar calendar = new GregorianCalendar(GMT_ZONE);

    public static String formatDate(long param0) {
        return THREAD_LOCAL.get().formatToBuffer(param0);
    }

    public static void appendDate(StringBuilder param0, long param1) {
        THREAD_LOCAL.get().appendToBuffer(param0, param1);
    }

    public static String formatDateStandalone(long param0) {
        StringBuilder v2 = new StringBuilder(28);
        HttpDateFormatter.appendDate(v2, param0);
        return v2.toString();
    }

    public String formatToBuffer(long param1) {
        this.buffer.setLength(0);
        this.calendar.setTimeInMillis(param1);
        int v3 = this.calendar.get(7);
        int v4 = this.calendar.get(5);
        int v5 = this.calendar.get(2);
        int v6 = this.calendar.get(1);
        int v7 = v6 / 100;
        v6 %= 100;
        int v8 = this.calendar.get(11);
        int v9 = this.calendar.get(12);
        int v10 = this.calendar.get(13);
        this.buffer.append(DAY_NAMES[v3]);
        this.buffer.append(',');
        this.buffer.append(' ');
        StringCache.appendChar(this.buffer, v4);
        this.buffer.append(' ');
        this.buffer.append(MONTH_NAMES[v5]);
        this.buffer.append(' ');
        StringCache.appendChar(this.buffer, v7);
        StringCache.appendChar(this.buffer, v6);
        this.buffer.append(' ');
        StringCache.appendChar(this.buffer, v8);
        this.buffer.append(':');
        StringCache.appendChar(this.buffer, v9);
        this.buffer.append(':');
        StringCache.appendChar(this.buffer, v10);
        this.buffer.append(" GMT");
        return this.buffer.toString();
    }

    public void appendToBuffer(StringBuilder param1, long param2) {
        this.calendar.setTimeInMillis(param2);
        int v4 = this.calendar.get(7);
        int v5 = this.calendar.get(5);
        int v6 = this.calendar.get(2);
        int v7 = this.calendar.get(1);
        v7 %= 10000;
        int v8 = (int)(param2 / 1000L % 86400L);
        int v9 = v8 % 60;
        int v10 = (v8 /= 60) % 60;
        int v11 = v8 / 60;
        param1.append(DAY_NAMES[v4]);
        param1.append(',');
        param1.append(' ');
        StringCache.appendChar(param1, v5);
        param1.append('-');
        param1.append(MONTH_NAMES[v6]);
        param1.append('-');
        StringCache.appendChar(param1, v7 / 100);
        StringCache.appendChar(param1, v7 % 100);
        param1.append(' ');
        StringCache.appendChar(param1, v11);
        param1.append(':');
        StringCache.appendChar(param1, v10);
        param1.append(':');
        StringCache.appendChar(param1, v9);
        param1.append(" GMT");
    }

    static {
        GMT_ZONE.setID("GMT");
        DAY_NAMES = new String[]{"Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        MONTH_NAMES = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec", "Jan"};
        THREAD_LOCAL = new ThreadLocal<HttpDateFormatter>(){

            @Override
            public HttpDateFormatter initialValue() {
                return new HttpDateFormatter();
            }
        };
        GMT_SUFFIX = HttpDateFormatter.formatDate(0L);
    }
}
