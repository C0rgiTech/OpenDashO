package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.support.http.AttributeValue;
import com.preemptive.dasho.support.http.auth.AuthSchemeCredentials;
import com.preemptive.dasho.support.http.auth.AuthenticationException;
import com.preemptive.dasho.support.http.HostPort2;
import com.preemptive.dasho.support.http.HttpClientConnection2;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.HttpResponse;
import java.util.Map;
import java.util.Queue;

public interface InsnVisitCallbacks {
    public boolean matchesModel(HostPort2 var1, HttpResponse var2, HttpContext var3);

    public Map<String, AttributeValue> createMap(HostPort2 var1, HttpResponse var2, HttpContext var3) throws AuthenticationException;

    public Queue<AuthSchemeCredentials> createQueue(Map<String, AttributeValue> var1, HostPort2 var2, HttpResponse var3, HttpContext var4) throws AuthenticationException;

    public void visitStart(HostPort2 var1, HttpClientConnection2 var2, HttpContext var3);

    public void visitEnd(HostPort2 var1, HttpClientConnection2 var2, HttpContext var3);
}
