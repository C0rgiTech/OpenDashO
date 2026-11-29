package com.preemptive.dasho;

import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.PropertyValueResolver;

public class NoopUserTokenHandler
implements PropertyValueResolver {
    public static final NoopUserTokenHandler INSTANCE = new NoopUserTokenHandler();

    @Override
    public Object getUserToken(HttpContext param1) {
        return null;
    }
}

