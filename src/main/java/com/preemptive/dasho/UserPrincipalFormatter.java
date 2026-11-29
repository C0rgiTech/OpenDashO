package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionCache;
import com.preemptive.dasho.CredentialsProvider2;

public class UserPrincipalFormatter
extends AbstractSessionCache {
    public UserPrincipalFormatter(String param1, CredentialsProvider2 param2) {
        super(param1, param2);
    }

    public String toString() {
        return "{User," + this.sessionContext.toString() + "}";
    }
}

