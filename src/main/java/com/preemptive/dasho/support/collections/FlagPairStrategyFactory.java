package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.http.HttpClientConnection2;
import com.preemptive.dasho.support.http.HttpConnectionFactory;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.auth.KerberosAuthScheme;
import com.preemptive.dasho.support.http.UrlHandler;

public class FlagPairStrategyFactory
implements UrlHandler,
HttpConnectionFactory {
    private final boolean firstFlag;
    private final boolean secondFlag;

    public FlagPairStrategyFactory(boolean param1, boolean param2) {
        this.firstFlag = param1;
        this.secondFlag = param2;
    }

    public FlagPairStrategyFactory() {
        this(true, true);
    }

    @Override
    public HttpClientConnection2 create(HttpContext param1) {
        return new KerberosAuthScheme(this.firstFlag, this.secondFlag);
    }
}
