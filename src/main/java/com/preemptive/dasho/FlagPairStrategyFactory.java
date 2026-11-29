package com.preemptive.dasho;

import com.preemptive.dasho.HttpClientConnection2;
import com.preemptive.dasho.HttpConnectionFactory;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.KerberosAuthScheme;
import com.preemptive.dasho.UrlHandler;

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

