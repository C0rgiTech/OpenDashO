package com.preemptive.dasho.support.io;

import com.preemptive.dasho.app.OptionSpecification;
import java.io.Serializable;
import java.util.Comparator;

public class PathSegmentComparator
implements Comparator<OptionSpecification>,
Serializable {
    public static final long serialVersionUID = 1L;

    @Override
    public int compare(OptionSpecification param1, OptionSpecification param2) {
        if (param1 == null && param2 == null) {
            return 0;
        }
        if (param1 == null) {
            return 1;
        }
        if (param2 != null) {
            return this.compareStrings(param1.name, param2.name);
        }
        return -1;
    }

    private final int compareStrings(String param1, String param2) {
        if (param1 == null && param2 == null) {
            return 0;
        }
        if (param1 == null) {
            return 1;
        }
        if (param2 == null) {
            return -1;
        }
        param1 = this.normalize(param1);
        param2 = this.normalize(param2);
        return param1.compareTo(param2);
    }

    private final String normalize(String param1) {
        return param1.replaceAll("-", "");
    }
}
