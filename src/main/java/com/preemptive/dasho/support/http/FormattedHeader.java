package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.GrowableCharBuffer;

public interface FormattedHeader
extends AttributeValue {
    public GrowableCharBuffer getBuffer();

    public int getValuePos();
}
