package com.preemptive.dasho.support.http;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLException;

@Deprecated
public interface X509HostnameVerifier
extends HostnameVerifier {
    public void verify(String var1, String[] var2, String[] var3) throws SSLException;
}
