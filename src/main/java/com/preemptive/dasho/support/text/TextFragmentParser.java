package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.http.AttributeValue;
import com.preemptive.dasho.support.logging.BoundsCounter;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.http.HttpRequestLine;
import com.preemptive.dasho.support.logging.ScanRuntimeException;

public interface TextFragmentParser {
    public boolean isVersionPresent(GrowableCharBuffer var1, BoundsCounter var2);

    public HttpRequestLine parseRequestLine(GrowableCharBuffer var1, BoundsCounter var2) throws ScanRuntimeException;

    public AttributeValue getVersionCharSequence(GrowableCharBuffer var1) throws ScanRuntimeException;
}
