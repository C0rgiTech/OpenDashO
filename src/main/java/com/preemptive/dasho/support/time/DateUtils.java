package com.preemptive.dasho.support.time;

import com.preemptive.dasho.app.ArgumentAssertions;
import java.lang.ref.SoftReference;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public final class DateUtils {
    private static final String[] DATE_PATTERNS = new String[]{"EEE, dd MMM yyyy HH:mm:ss zzz", "EEE, dd-MMM-yy HH:mm:ss zzz", "EEE MMM d HH:mm:ss yyyy"};
    private static final Date DEFAULT_START_DATE;
    public static final TimeZone GMT_ZONE;

    public static Date parseDate(String param0, String[] param1) {
        return DateUtils.parseDateWithStart(param0, param1, null);
    }

    public static Date parseDateWithStart(String param0, String[] param1, Date param2) {
        Date v4;
        ArgumentAssertions.checkNotNull(param0, "Date value");
        String[] v3 = param1 != null ? param1 : DATE_PATTERNS;
        Date date = v4 = param2 != null ? param2 : DEFAULT_START_DATE;
        String v5 = param0;
        if (v5.length() > 1 && v5.startsWith("'") && v5.endsWith("'")) {
            v5 = v5.substring(1, v5.length() - 1);
        }
        String[] v6 = v3;
        int v7 = v6.length;
        int v8 = 0;
        while (v8 < v7) {
            String v9 = v6[v8];
            SimpleDateFormat v10 = DateFormatter.createFormat(v9);
            v10.set2DigitYearStart(v4);
            ParsePosition v11 = new ParsePosition(0);
            Date v12 = v10.parse(v5, v11);
            if (v11.getIndex() != 0) {
                return v12;
            }
            ++v8;
        }
        return null;
    }

    static {
        GMT_ZONE = TimeZone.getTimeZone("GMT");
        Calendar v0 = Calendar.getInstance();
        v0.setTimeZone(GMT_ZONE);
        v0.set(2000, 0, 1, 0, 0, 0);
        v0.set(14, 0);
        DEFAULT_START_DATE = v0.getTime();
    }

    public static final class DateFormatter {
        private static final ThreadLocal<SoftReference<Map<String, SimpleDateFormat>>> FORMATS = new ThreadLocal();

        public static SimpleDateFormat createFormat(String param0) {
            SimpleDateFormat v3;
            SoftReference<Map<String, SimpleDateFormat>> v1 = FORMATS.get();
            Map<String, SimpleDateFormat> v2 = v1 == null ? null : v1.get();
            if (v2 == null) {
                v2 = new HashMap<String, SimpleDateFormat>();
                FORMATS.set(new SoftReference<Map<String, SimpleDateFormat>>(v2));
            }
            if ((v3 = v2.get(param0)) != null) return v3;
            v3 = new SimpleDateFormat(param0, Locale.US);
            v3.setTimeZone(TimeZone.getTimeZone("GMT"));
            v2.put(param0, v3);
            return v3;
        }
    }
}
