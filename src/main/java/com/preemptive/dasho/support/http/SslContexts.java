package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.UnexpectedStateException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import javax.net.ssl.SSLContext;

public class SslContexts {
    public static SSLContext createContext() throws UnexpectedStateException {
        try {
            SSLContext v0 = SSLContext.getInstance("TLS");
            v0.init(null, null, null);
            SSLContext sSLContext = v0;
            return sSLContext;
        }
        catch (NoSuchAlgorithmException v0) {
            throw new UnexpectedStateException(v0.getMessage(), v0);
        }
        catch (KeyManagementException v0) {
            throw new UnexpectedStateException(v0.getMessage(), v0);
        }
    }

    public static SSLContext getDefaultContext() throws UnexpectedStateException {
        SSLContext sSLContext;
        try {
            sSLContext = SSLContext.getDefault();
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            return SslContexts.createContext();
        }
        return sSLContext;
    }
}
