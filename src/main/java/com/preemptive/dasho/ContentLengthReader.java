package com.preemptive.dasho;

import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;

public interface ContentLengthReader {
    public long getKeepAliveDuration(HttpResponse var1, HttpContext var2);
}

