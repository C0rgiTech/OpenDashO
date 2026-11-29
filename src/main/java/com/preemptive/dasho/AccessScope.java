package com.preemptive.dasho;

import com.preemptive.dasho.StringUtils;

public enum AccessScope {
    NONE,
    PRIVATE,
    NON_PUBLIC,
    ALL;


    public static AccessScope parse(String param0) {
        AccessScope v1 = NONE;
        if (StringUtils.isNumeric(param0)) return v1;
        param0 = param0.trim().toUpperCase().replace('-', '_');
        try {
            return AccessScope.valueOf(param0);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return v1;
        }
    }

    public String toString() {
        return this.name().toLowerCase().replace('_', '-');
    }
}

