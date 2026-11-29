package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNamedElement;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.AuthenticationException;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.HttpResponse3;

public interface HttpClientConnection2 {
    public void processChallenge(AttributeValue var1) throws AuthenticationException;

    public String getSchemeName();

    public String getRealm();

    public boolean isConnectionBased();

    public boolean isComplete();

    @Deprecated
    public AttributeValue authenticate(Credentials2 var1, HttpResponse3 var2) throws AbstractNamedElement;
}

