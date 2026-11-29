package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.support.http.server.AbstractSessionCache;

public class UserPrincipalFormatter
extends AbstractSessionCache {
    public UserPrincipalFormatter(String param1, CredentialsProvider2 param2) {
        super(param1, param2);
    }

    public String toString() {
        return "{User," + this.sessionContext.toString() + "}";
    }
}
