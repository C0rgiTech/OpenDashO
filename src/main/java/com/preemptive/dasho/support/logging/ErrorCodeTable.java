package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.collections.CollectionFactory;
import java.util.HashMap;

public class ErrorCodeTable {
    private static final HashMap<String, Integer> ERROR_CODES = CollectionFactory.newHashMap();

    public static boolean isValidCode(int param0) {
        if (param0 <= 0) return false;
        if (param0 >= 10) return false;
        return true;
    }

    static {
        ERROR_CODES.put("generic-error", 1);
        ERROR_CODES.put("no-such-class", 2);
        ERROR_CODES.put("no-such-field", 3);
        ERROR_CODES.put("no-such-method", 4);
        ERROR_CODES.put("illegal-class-access", 5);
        ERROR_CODES.put("illegal-field-access", 6);
        ERROR_CODES.put("illegal-method-access", 7);
        ERROR_CODES.put("class-change-error", 8);
        ERROR_CODES.put("instantiation-error", 9);
    }
}
