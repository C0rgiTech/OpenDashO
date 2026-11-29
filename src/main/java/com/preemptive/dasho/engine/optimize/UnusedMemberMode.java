package com.preemptive.dasho.engine.optimize;

import com.preemptive.dasho.support.text.StringUtils;

public enum UnusedMemberMode {
    UNUSED,
    NONE,
    UNUSED_NON_PUBLIC;


    public static UnusedMemberMode parse(String param0) {
        UnusedMemberMode v1 = NONE;
        if (StringUtils.isNumeric(param0)) return v1;
        param0 = param0.trim().toUpperCase().replace('-', '_');
        try {
            if (param0.equals("ALL")) return UNUSED;
            if (!param0.equals("ONLYNONPUBLICS")) return UnusedMemberMode.valueOf(param0);
            return UNUSED_NON_PUBLIC;
        }
        catch (IllegalArgumentException illegalArgumentException) {}
        return v1;
    }

    public String toString() {
        return this.name().toLowerCase().replace('_', '-');
    }
}
