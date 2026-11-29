package com.preemptive.dasho.support.http;

import com.preemptive.dasho.project.xml.DomainSuffixValidator;
import javax.net.ssl.SSLException;

@Deprecated
public class StrictHostnameVerifier
extends DomainSuffixValidator {
    public static final StrictHostnameVerifier INSTANCE = new StrictHostnameVerifier();

    @Override
    public final void verify(String param1, String[] param2, String[] param3) throws SSLException {
        this.match(param1, param2, param3, true);
    }

    public final String toString() {
        return "STRICT";
    }
}
