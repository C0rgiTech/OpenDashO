package com.preemptive.dasho.support.http;

import com.preemptive.dasho.project.xml.DomainSuffixValidator;

@Deprecated
public class AllowAllHostnameVerifier
extends DomainSuffixValidator {
    public static final AllowAllHostnameVerifier INSTANCE = new AllowAllHostnameVerifier();

    @Override
    public final void verify(String param1, String[] param2, String[] param3) {
    }

    public final String toString() {
        return "ALLOW_ALL";
    }
}
