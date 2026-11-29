package com.preemptive.dasho.support.http;

import com.preemptive.dasho.project.rules.PropertyValueResolver;

public class NoopUserTokenHandler
implements PropertyValueResolver {
    public static final NoopUserTokenHandler INSTANCE = new NoopUserTokenHandler();

    @Override
    public Object getUserToken(HttpContext param1) {
        return null;
    }
}
