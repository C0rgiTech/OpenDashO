package com.preemptive.dasho;

import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.ScanRuntimeException;

public interface AttributeValue
extends NameValuePair2 {
    public NamedItemRegistry[] getElements() throws ScanRuntimeException;
}

