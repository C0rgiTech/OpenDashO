package com.preemptive.dasho;

import com.preemptive.dasho.AuthScope2;
import com.preemptive.dasho.Credentials2;

public interface CredentialsProvider {
    public void setCredentials(AuthScope2 var1, Credentials2 var2);

    public Credentials2 getScope(AuthScope2 var1);
}

