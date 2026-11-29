package com.preemptive.dasho.support.http;

import com.preemptive.dasho.project.rules.AbstractNamedElement;
import com.preemptive.dasho.support.http.auth.AuthenticationException;
import com.preemptive.dasho.support.http.auth.Credentials2;

public interface HttpClientConnection2 {
    public void processChallenge(AttributeValue var1) throws AuthenticationException;

    public String getSchemeName();

    public String getRealm();

    public boolean isConnectionBased();

    public boolean isComplete();

    @Deprecated
    public AttributeValue authenticate(Credentials2 var1, HttpResponse3 var2) throws AbstractNamedElement;
}
