package com.preemptive.dasho;

import com.preemptive.dasho.NameValuePair2;

public interface NamedItemRegistry {
    public String getName();

    public String getDescription();

    public NameValuePair2[] getItems();

    public NameValuePair2 findRule(String var1);
}

