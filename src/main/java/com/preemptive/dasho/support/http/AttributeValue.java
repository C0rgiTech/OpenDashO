package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ScanRuntimeException;

public interface AttributeValue
extends NameValuePair2 {
    public NamedItemRegistry[] getElements() throws ScanRuntimeException;
}
