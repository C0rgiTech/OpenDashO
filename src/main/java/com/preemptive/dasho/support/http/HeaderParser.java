package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.BoundsCounter;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.logging.ScanRuntimeException;

public interface HeaderParser {
    public NamedItemRegistry[] parseHeaders(GrowableCharBuffer var1, BoundsCounter var2) throws ScanRuntimeException;

    public NamedItemRegistry parseHeader(GrowableCharBuffer var1, BoundsCounter var2) throws ScanRuntimeException;
}
