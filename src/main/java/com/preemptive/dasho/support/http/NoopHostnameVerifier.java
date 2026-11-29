package com.preemptive.dasho.support.http;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;

public class NoopHostnameVerifier
implements HostnameVerifier {
    public static final NoopHostnameVerifier INSTANCE = new NoopHostnameVerifier();

    @Override
    public boolean verify(String param1, SSLSession param2) {
        return true;
    }

    public final String toString() {
        return "NO_OP";
    }
}
