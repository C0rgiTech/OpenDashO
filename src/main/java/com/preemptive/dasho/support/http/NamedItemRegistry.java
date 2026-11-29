package com.preemptive.dasho.support.http;


public interface NamedItemRegistry {
    public String getName();

    public String getDescription();

    public NameValuePair2[] getItems();

    public NameValuePair2 findRule(String var1);
}
