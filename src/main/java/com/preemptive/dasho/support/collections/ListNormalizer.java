package com.preemptive.dasho.support.collections;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

public class ListNormalizer
implements Cloneable,
Serializable {
    private static final String[] EMPTY_STRING_ARRAY = new String[0];

    public static <E> List<E> toList(Object param0, boolean param1) {
        if (param0 == null) {
            if (param1) {
                return null;
            }
            return Collections.emptyList();
        }
        if (param0 instanceof List) {
            return (List)param0;
        }
        return (List)Collections.singletonList(param0);
    }
}
