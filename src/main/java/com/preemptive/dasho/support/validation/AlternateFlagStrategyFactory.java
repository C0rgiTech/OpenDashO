package com.preemptive.dasho.support.validation;

import com.preemptive.dasho.support.http.HttpClientConnection2;
import com.preemptive.dasho.support.http.HttpConnectionFactory;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.auth.NegotiateAuthScheme;
import com.preemptive.dasho.support.http.UrlHandler;

public class AlternateFlagStrategyFactory
implements UrlHandler,
HttpConnectionFactory {
    private final boolean firstFlag;
    private final boolean secondFlag;

    public AlternateFlagStrategyFactory(boolean param1, boolean param2) {
        this.firstFlag = param1;
        this.secondFlag = param2;
    }

    public AlternateFlagStrategyFactory() {
        this(true, true);
    }

    @Override
    public HttpClientConnection2 create(HttpContext param1) {
        return new NegotiateAuthScheme(this.firstFlag, this.secondFlag);
    }
}
