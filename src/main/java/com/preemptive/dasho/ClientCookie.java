package com.preemptive.dasho;

import com.preemptive.dasho.HttpCookie;

public interface ClientCookie
extends HttpCookie {
    public String getAttribute(String var1);

    public boolean containsAttribute(String var1);
}

