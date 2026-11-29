package com.preemptive.dasho.support.http.auth;

import java.security.Principal;
import java.util.Map;

public interface CredentialsProvider2 {
    public static final CredentialsProvider2 UNAUTHENTICATED = new Credentials(){

        @Override
        public Principal getUserPrincipal() {
            return null;
        }

        @Override
        public boolean isCredentialsProvided(String param1, AuthScope param2) {
            return false;
        }

        public String toString() {
            return "UNAUTHENTICATED";
        }
    };

    public Principal getUserPrincipal();

    public boolean isCredentialsProvided(String var1, AuthScope var2);

    public static interface Credentials
    extends CredentialsProvider2 {
    }

    public static interface AuthScope {
        public String getScheme();

        public Map<String, String> getInitParameters();
    }
}
