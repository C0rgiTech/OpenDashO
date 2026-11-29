package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNamedElement;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.HttpClientConnection2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;

public interface SessionTransport
extends HttpClientConnection2 {
    public AttributeValue authenticateWithContext(Credentials2 var1, HttpResponse3 var2, HttpContext var3) throws AbstractNamedElement;
}

