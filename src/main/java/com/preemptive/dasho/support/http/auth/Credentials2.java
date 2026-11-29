package com.preemptive.dasho.support.http.auth;

import java.security.Principal;

public interface Credentials2 {
    public Principal getUserPrincipal();

    public String getPassword();
}
