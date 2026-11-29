package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.http.auth.CredentialsProvider2;
import com.preemptive.dasho.support.http.SessionValueAccessor;
import javax.servlet.ServletRequest;

public interface WebSession {
    public String getId();

    public CredentialsProvider2 createAttribute(String var1, Object var2, ServletRequest var3);

    public boolean isAttributeExpired(CredentialsProvider2 var1);

    public SessionValueAccessor getAttributes();

    public void setAttributes(SessionValueAccessor var1);

    public void addAttribute(CredentialsProvider2 var1);
}
