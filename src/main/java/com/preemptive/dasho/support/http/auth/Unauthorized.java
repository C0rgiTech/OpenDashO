package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.support.http.HttpRequestConfig;
import java.util.Collection;

public class Unauthorized
extends AuthSchemeSelector {
    public static final Unauthorized INSTANCE = new Unauthorized();

    public Unauthorized() {
        super(401, "WWW-Authenticate");
    }

    @Override
    public final Collection<String> getHeaderValues(HttpRequestConfig param1) {
        return param1.getTargetPreferredAuthSchemes();
    }
}
