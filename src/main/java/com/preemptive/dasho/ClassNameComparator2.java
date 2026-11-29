package com.preemptive.dasho;

import com.preemptive.dasho.HttpCookie;
import java.io.Serializable;
import java.util.Comparator;

public class ClassNameComparator2
implements Serializable,
Comparator<HttpCookie> {
    public static final ClassNameComparator2 INSTANCE = new ClassNameComparator2();
    private static final long serialVersionUID = 7523645369616405818L;

    private final String getSortKey(HttpCookie param1) {
        String v2 = param1.getPath();
        if (v2 == null) {
            v2 = "/";
        }
        if (!v2.endsWith("/")) {
            v2 = v2 + '/';
        }
        return v2;
    }

    @Override
    public int compare(HttpCookie param1, HttpCookie param2) {
        String v4;
        String v3 = this.getSortKey(param1);
        if (v3.equals(v4 = this.getSortKey(param2))) {
            return 0;
        }
        if (v3.startsWith(v4)) {
            return -1;
        }
        if (v4.startsWith(v3)) {
            return 1;
        }
        return 0;
    }
}

