package com.preemptive.dasho;

import com.preemptive.dasho.HttpCookie;
import java.io.Serializable;
import java.util.Comparator;

public class HostInfoComparator
implements Serializable,
Comparator<HttpCookie> {
    private static final long serialVersionUID = 4466565437490631532L;

    @Override
    public int compare(HttpCookie param1, HttpCookie param2) {
        String v5;
        String v4;
        int v3 = param1.getLabel().compareTo(param2.getLabel());
        if (v3 == 0) {
            v4 = param1.getDescription();
            if (v4 == null) {
                v4 = "";
            } else if (v4.indexOf(46) == -1) {
                v4 = v4 + ".local";
            }
            if ((v5 = param2.getDescription()) == null) {
                v5 = "";
            } else if (v5.indexOf(46) == -1) {
                v5 = v5 + ".local";
            }
            v3 = v4.compareToIgnoreCase(v5);
        }
        if (v3 != 0) return v3;
        v4 = param1.getPath();
        if (v4 == null) {
            v4 = "/";
        }
        if ((v5 = param2.getPath()) != null) return v4.compareTo(v5);
        v5 = "/";
        return v4.compareTo(v5);
    }
}

