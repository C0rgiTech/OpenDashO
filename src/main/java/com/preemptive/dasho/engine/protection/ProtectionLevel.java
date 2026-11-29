package com.preemptive.dasho.engine.protection;

public enum ProtectionLevel {
    None,
    Integral,
    Confidential;


    public static ProtectionLevel fromCode(int param0) {
        if (param0 < -1 || param0 > 2) {
            throw new IllegalArgumentException("Expected -1, 0, 1, or 2, not: " + param0);
        }
        if (param0 != -1) {
            return ProtectionLevel.values()[param0];
        }
        return None;
    }

    public ProtectionLevel min(ProtectionLevel param1) {
        if (this.compareTo(param1) < 0) {
            return this;
        }
        return param1;
    }
}
