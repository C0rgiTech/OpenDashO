package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.ScanRuntimeException;

public interface TextFragmentParser {
    public boolean isVersionPresent(GrowableCharBuffer var1, BoundsCounter var2);

    public HttpRequestLine parseRequestLine(GrowableCharBuffer var1, BoundsCounter var2) throws ScanRuntimeException;

    public AttributeValue getVersionCharSequence(GrowableCharBuffer var1) throws ScanRuntimeException;
}

