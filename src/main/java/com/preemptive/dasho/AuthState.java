package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AuthSchemeCredentials;
import com.preemptive.dasho.AuthScope2;
import com.preemptive.dasho.ChallengeState;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.HttpClientConnection2;
import java.util.Queue;

public class AuthState {
    private ChallengeState state = ChallengeState.UNCHALLENGED;
    private HttpClientConnection2 authScheme;
    private AuthScope2 authScope;
    private Credentials2 credentials;
    private Queue<AuthSchemeCredentials> authOptions;

    public void reset() {
        this.state = ChallengeState.UNCHALLENGED;
        this.authOptions = null;
        this.authScheme = null;
        this.authScope = null;
        this.credentials = null;
    }

    public ChallengeState getState() {
        return this.state;
    }

    public void setState(ChallengeState param1) {
        this.state = param1 != null ? param1 : ChallengeState.UNCHALLENGED;
    }

    public HttpClientConnection2 getAuthScheme() {
        return this.authScheme;
    }

    public Credentials2 getCredentials() {
        return this.credentials;
    }

    public void update(HttpClientConnection2 param1, Credentials2 param2) {
        ArgumentAssertions.checkNotNull(param1, "Auth scheme");
        ArgumentAssertions.checkNotNull(param2, "Credentials");
        this.authScheme = param1;
        this.credentials = param2;
        this.authOptions = null;
    }

    public Queue<AuthSchemeCredentials> getAuthOptions() {
        return this.authOptions;
    }

    public boolean isValid() {
        if (this.authScheme == null) return false;
        if (!this.authScheme.isConnectionBased()) return false;
        return true;
    }

    public void setAuthOptions(Queue<AuthSchemeCredentials> param1) {
        ArgumentAssertions.checkCollectionNotEmpty(param1, "Queue of auth options");
        this.authOptions = param1;
        this.authScheme = null;
        this.credentials = null;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("state:").append((Object)this.state).append(";");
        if (this.authScheme != null) {
            v1.append("auth scheme:").append(this.authScheme.getSchemeName()).append(";");
        }
        if (this.credentials == null) {
            return v1.toString();
        }
        v1.append("credentials present");
        return v1.toString();
    }
}

