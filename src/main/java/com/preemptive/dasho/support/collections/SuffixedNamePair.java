package com.preemptive.dasho.support.collections;

public final class SuffixedNamePair {
    private final String prefix;
    private final String suffix;

    public SuffixedNamePair(String param1, String param2) {
        if (param2 == null) {
            throw new NullPointerException("Suffix must be provided.");
        }
        this.prefix = param1;
        this.suffix = param2;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public String getSuffix() {
        return this.suffix;
    }
}
