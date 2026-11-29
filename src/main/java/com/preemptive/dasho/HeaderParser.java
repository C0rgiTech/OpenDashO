package com.preemptive.dasho;

import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.ScanRuntimeException;

public interface HeaderParser {
    public NamedItemRegistry[] parseHeaders(GrowableCharBuffer var1, BoundsCounter var2) throws ScanRuntimeException;

    public NamedItemRegistry parseHeader(GrowableCharBuffer var1, BoundsCounter var2) throws ScanRuntimeException;
}

