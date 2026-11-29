package com.preemptive.dasho.support.http;

import com.preemptive.dasho.project.xml.DomainSuffixValidator;
import javax.net.ssl.SSLException;

@Deprecated
public class BrowserCompatibleHostnameVerifier
extends DomainSuffixValidator {
    public static final BrowserCompatibleHostnameVerifier INSTANCE = new BrowserCompatibleHostnameVerifier();

    @Override
    public final void verify(String param1, String[] param2, String[] param3) throws SSLException {
        this.match(param1, param2, param3, false);
    }

    public final String toString() {
        return "BROWSER_COMPATIBLE";
    }
}
