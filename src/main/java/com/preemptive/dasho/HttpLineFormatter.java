package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpStatusLine;

public interface HttpLineFormatter {
    public GrowableCharBuffer generateRequestLine(GrowableCharBuffer var1, HttpStatusLine var2);

    public GrowableCharBuffer generateHeader(GrowableCharBuffer var1, AttributeValue var2);
}

