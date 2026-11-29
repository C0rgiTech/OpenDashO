package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.HttpClientConnection2;

public final class AuthSchemeCredentials {
    private final HttpClientConnection2 authScheme;
    private final Credentials2 credentials;

    public AuthSchemeCredentials(HttpClientConnection2 param1, Credentials2 param2) {
        ArgumentAssertions.checkNotNull(param1, "Auth scheme");
        ArgumentAssertions.checkNotNull(param2, "User credentials");
        this.authScheme = param1;
        this.credentials = param2;
    }

    public HttpClientConnection2 getAuthScheme() {
        return this.authScheme;
    }

    public Credentials2 getCredentials() {
        return this.credentials;
    }

    public String toString() {
        return this.authScheme.toString();
    }
}

