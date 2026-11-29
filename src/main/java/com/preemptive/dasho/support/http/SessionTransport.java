package com.preemptive.dasho.support.http;

import com.preemptive.dasho.project.rules.AbstractNamedElement;
import com.preemptive.dasho.support.http.auth.Credentials2;

public interface SessionTransport
extends HttpClientConnection2 {
    public AttributeValue authenticateWithContext(Credentials2 var1, HttpResponse3 var2, HttpContext var3) throws AbstractNamedElement;
}
