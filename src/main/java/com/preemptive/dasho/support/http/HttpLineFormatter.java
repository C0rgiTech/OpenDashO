package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.GrowableCharBuffer;

public interface HttpLineFormatter {
    public GrowableCharBuffer generateRequestLine(GrowableCharBuffer var1, HttpStatusLine var2);

    public GrowableCharBuffer generateHeader(GrowableCharBuffer var1, AttributeValue var2);
}
