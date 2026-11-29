package com.preemptive.dasho.support.http.auth;
import com.preemptive.dasho.support.io.CloseableBuffer;


import com.preemptive.dasho.support.http.HttpClientConnection2;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.ManagedHttpClientConnection;
import com.preemptive.dasho.project.rules.PropertyValueResolver;
import com.preemptive.dasho.support.http.RequestConfig;
import java.security.Principal;
import javax.net.ssl.SSLSession;

public class LoginServiceAuthenticator
implements PropertyValueResolver {
    public static final LoginServiceAuthenticator INSTANCE = new LoginServiceAuthenticator();

    @Override
    public Object getUserToken(HttpContext param1) {
        CloseableBuffer v5;
        RequestConfig v2 = RequestConfig.adapt(param1);
        Principal v3 = null;
        AuthState v4 = v2.getSchemeRegistry();
        if (v4 != null && (v3 = LoginServiceAuthenticator.getPrincipal(v4)) == null) {
            AuthState v7 = v2.getAuthSchemeRegistry();
            v3 = LoginServiceAuthenticator.getPrincipal(v7);
        }
        if (v3 != null) return v3;
        v5 = v2.getConnection();
        if (!v5.hasRemaining()) return v3;
        if (!(v5 instanceof ManagedHttpClientConnection)) return v3;
        SSLSession v6 = ((ManagedHttpClientConnection)v5).getSSLSession();
        if (v6 == null) return v3;
        return v6.getLocalPrincipal();
    }

    private static Principal getPrincipal(AuthState param0) {
        Credentials2 v2;
        HttpClientConnection2 v1 = param0.getAuthScheme();
        if (v1 != null && v1.isComplete() && v1.isConnectionBased() && (v2 = param0.getCredentials()) != null) {
            return v2.getUserPrincipal();
        }
        return null;
    }
}
