package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AuthScope2;
import com.preemptive.dasho.AuthenticationScopeCache;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.CredentialsProvider;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.NTCredentials;
import com.preemptive.dasho.UsernamePasswordCredentials;
import java.net.Authenticator;
import java.net.PasswordAuthentication;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AuthScopeCredentialsProvider
implements CredentialsProvider {
    private static final Map<String, String> credentialCache = new ConcurrentHashMap<String, String>();
    private final AuthenticationScopeCache authenticationScopeCache = new AuthenticationScopeCache();

    private static String getCredential(String param0) {
        String string;
        if (param0 == null) {
            return null;
        }
        String v1 = credentialCache.get(param0);
        if (v1 != null) {
            string = v1;
            return string;
        }
        string = param0;
        return string;
    }

    @Override
    public void setCredentials(AuthScope2 param1, Credentials2 param2) {
        this.authenticationScopeCache.setCredentials(param1, param2);
    }

    private static PasswordAuthentication requestCredentials(String param0, AuthScope2 param1, Authenticator.RequestorType param2) {
        return Authenticator.requestPasswordAuthentication(param1.getScheme(), null, param1.getPort(), param0, null, AuthScopeCredentialsProvider.getCredential(param1.getRealm()), null, param2);
    }

    @Override
    public Credentials2 getScope(AuthScope2 param1) {
        Credentials2 credentials2;
        ArgumentAssertions.checkNotNull(param1, "Auth scope");
        Credentials2 v2 = this.authenticationScopeCache.getScope(param1);
        if (v2 != null) {
            return v2;
        }
        String v3 = param1.getScheme();
        if (v3 == null) return null;
        HostPort2 v4 = param1.getHost();
        String v5 = v4 != null ? v4.getScheme() : (param1.getPort() == 443 ? "https" : "http");
        PasswordAuthentication v6 = AuthScopeCredentialsProvider.requestCredentials(v5, param1, Authenticator.RequestorType.SERVER);
        if (v6 == null) {
            v6 = AuthScopeCredentialsProvider.requestCredentials(v5, param1, Authenticator.RequestorType.PROXY);
        }
        if (v6 == null && (v6 = AuthScopeCredentialsProvider.getPasswordAuthentication("http", param1)) == null) {
            v6 = AuthScopeCredentialsProvider.getPasswordAuthentication("https", param1);
        }
        if (v6 == null) return null;
        String v7 = System.getProperty("http.auth.ntlm.domain");
        if (v7 != null) {
            return new NTCredentials(v6.getUserName(), new String(v6.getPassword()), null, v7);
        }
        if ("NTLM".equalsIgnoreCase(param1.getRealm())) {
            credentials2 = new NTCredentials(v6.getUserName(), new String(v6.getPassword()), null, null);
            return credentials2;
        }
        credentials2 = new UsernamePasswordCredentials(v6.getUserName(), new String(v6.getPassword()));
        return credentials2;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static PasswordAuthentication getPasswordAuthentication(String param0, AuthScope2 param1) {
        String v5;
        String v2 = System.getProperty(param0 + ".proxyHost");
        if (v2 == null) {
            return null;
        }
        String v3 = System.getProperty(param0 + ".proxyPort");
        if (v3 == null) {
            return null;
        }
        try {
            AuthScope2 v4 = new AuthScope2(v2, Integer.parseInt(v3));
            if (param1.compareTo(v4) < 0) return null;
            v5 = System.getProperty(param0 + ".proxyUser");
            if (v5 == null) {
                return null;
            }
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
        {
            String v6 = System.getProperty(param0 + ".proxyPassword");
            return new PasswordAuthentication(v5, v6 != null ? v6.toCharArray() : new char[]{});
        }
    }

    static {
        credentialCache.put("Basic".toUpperCase(Locale.ROOT), "Basic");
        credentialCache.put("Digest".toUpperCase(Locale.ROOT), "Digest");
        credentialCache.put("NTLM".toUpperCase(Locale.ROOT), "NTLM");
        credentialCache.put("Negotiate".toUpperCase(Locale.ROOT), "SPNEGO");
        credentialCache.put("Kerberos".toUpperCase(Locale.ROOT), "Kerberos");
    }
}

