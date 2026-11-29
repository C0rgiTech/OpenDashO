package com.preemptive.dasho.support.collections;

import java.io.Serializable;
import java.util.Comparator;

public class CaseInsensitiveComparator
implements Comparator<String>,
Serializable {
    private static final long serialVersionUID = 110100L;

    @Override
    public int compare(String param1, String param2) {
        if (param1 == null) {
            if (param2 == null) {
                return 0;
            }
            return -1;
        }
        return param1.compareToIgnoreCase(param2);
    }
}
