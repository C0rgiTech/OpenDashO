package com.preemptive.dasho.support.collections;

public final class LabeledValue {
    public String key;
    public String displayName;
    public final String name;
    public final String value;
    public boolean overridden;

    public LabeledValue(String param1, String param2) {
        this.name = param1;
        this.value = param2;
    }
}
