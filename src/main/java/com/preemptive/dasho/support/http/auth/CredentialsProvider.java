package com.preemptive.dasho.support.http.auth;


public interface CredentialsProvider {
    public void setCredentials(AuthScope2 var1, Credentials2 var2);

    public Credentials2 getScope(AuthScope2 var1);
}
