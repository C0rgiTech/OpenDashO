package com.preemptive.dasho;

import com.preemptive.dasho.DateRangeEntry;
import com.preemptive.dasho.HttpCookie;
import java.util.Comparator;
import java.util.Date;

public class CookieNameComparator
implements Comparator<HttpCookie> {
    public static final CookieNameComparator INSTANCE = new CookieNameComparator();

    private final int nameLength(HttpCookie param1) {
        String v2 = param1.getPath();
        if (v2 == null) return 1;
        int n = v2.length();
        return n;
    }

    @Override
    public int compare(HttpCookie param1, HttpCookie param2) {
        int v3 = this.nameLength(param1);
        int v4 = this.nameLength(param2);
        int v5 = v4 - v3;
        if (v5 == 0 && param1 instanceof DateRangeEntry && param2 instanceof DateRangeEntry) {
            Date v6 = ((DateRangeEntry)param1).getEndDate();
            Date v7 = ((DateRangeEntry)param2).getEndDate();
            if (v6 != null && v7 != null) {
                return (int)(v6.getTime() - v7.getTime());
            }
        }
        return v5;
    }
}

