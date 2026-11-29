package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.GrowableCharBuffer;

public interface FormattedHeader
extends AttributeValue {
    public GrowableCharBuffer getBuffer();

    public int getValuePos();
}

