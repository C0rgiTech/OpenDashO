package com.preemptive.dasho.support.http;

public class NameValuePair {
    private final String name;
    private final String value;

    public NameValuePair(String param1, String param2) {
        this.name = param1;
        this.value = param2;
    }

    public String getName() {
        return this.name;
    }

    public String getValue() {
        return this.value;
    }
}
