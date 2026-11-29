package com.preemptive.dasho;

import com.preemptive.dasho.AllowAllHostnameVerifier;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.BrowserCompatibleHostnameVerifier;
import com.preemptive.dasho.DefaultHostnameVerifier;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.PublicSuffixListProvider;
import com.preemptive.dasho.SocketConnector;
import com.preemptive.dasho.SslContexts;
import com.preemptive.dasho.StrictHostnameVerifier;
import com.preemptive.dasho.TypeResolverRegistry;
import com.preemptive.dasho.UnreachableStateException;
import com.preemptive.dasho.X509HostnameVerifier;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;
import javax.net.SocketFactory;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.security.auth.x500.X500Principal;

public class SocketConnector3
implements SocketConnector {
    @Deprecated
    public static final X509HostnameVerifier socketFactory = AllowAllHostnameVerifier.INSTANCE;
    @Deprecated
    public static final X509HostnameVerifier plainSocketFactory = BrowserCompatibleHostnameVerifier.INSTANCE;
    @Deprecated
    public static final X509HostnameVerifier sslSocketFactory = StrictHostnameVerifier.INSTANCE;
    private static final List<Pattern> supportedProtocols = Collections.unmodifiableList(Arrays.asList(Pattern.compile("^(TLS|SSL)_(NULL|ECDH_anon|DH_anon|DH_anon_EXPORT|DHE_RSA_EXPORT|DHE_DSS_EXPORT|DSS_EXPORT|DH_DSS_EXPORT|DH_RSA_EXPORT|RSA_EXPORT|KRB5_EXPORT)_(.*)", 2), Pattern.compile("^(TLS|SSL)_(.*)_WITH_(NULL|DES_CBC|DES40_CBC|DES_CBC_40|3DES_EDE_CBC|RC4_128|RC4_40|RC2_CBC_40)_(.*)", 2)));
    private final ProgressEventListener schemeRegistry = TypeResolverRegistry.getResolver(this.getClass());
    private final SSLSocketFactory secureSocketFactory;
    private final HostnameVerifier hostnameVerifier;
    private final String[] enabledProtocols;
    private final String[] enabledCipherSuites;

    public static HostnameVerifier getHostnameVerifier() {
        return new DefaultHostnameVerifier(PublicSuffixListProvider.getInstance());
    }

    public static SocketConnector3 copy() throws UnreachableStateException {
        return new SocketConnector3(SslContexts.createContext(), SocketConnector3.getHostnameVerifier());
    }

    public static boolean isSecureScheme(String param0) {
        for (Pattern v2 : supportedProtocols) {
            if (!v2.matcher(param0).matches()) continue;
            return true;
        }
        return false;
    }

    public SocketConnector3(SSLContext param1, HostnameVerifier param2) {
        this(ArgumentAssertions.checkNotNull(param1, "SSL context").getSocketFactory(), null, null, param2);
    }

    public SocketConnector3(SSLContext param1, String[] param2, String[] param3, HostnameVerifier param4) {
        this(ArgumentAssertions.checkNotNull(param1, "SSL context").getSocketFactory(), param2, param3, param4);
    }

    public SocketConnector3(SSLSocketFactory param1, String[] param2, String[] param3, HostnameVerifier param4) {
        this.secureSocketFactory = ArgumentAssertions.checkNotNull(param1, "SSL socket factory");
        this.enabledProtocols = param2;
        this.enabledCipherSuites = param3;
        this.hostnameVerifier = param4 != null ? param4 : SocketConnector3.getHostnameVerifier();
    }

    public void prepareSocket(SSLSocket param1) throws IOException {
    }

    @Override
    public Socket createSocket(HttpContext param1) throws IOException {
        return SocketFactory.getDefault().createSocket();
    }

    @Override
    public Socket connectSocket(int param1, Socket param2, HostPort2 param3, InetSocketAddress param4, InetSocketAddress param5, HttpContext param6) throws IOException {
        ArgumentAssertions.checkNotNull(param3, "HTTP host");
        ArgumentAssertions.checkNotNull(param4, "Remote address");
        Socket v7 = param2 != null ? param2 : this.createSocket(param6);
        if (param5 != null) {
            v7.bind(param5);
        }
        if (param1 > 0 && v7.getSoTimeout() == 0) {
            v7.setSoTimeout(param1);
        }
        if (this.schemeRegistry.isProcessRunning()) {
            this.schemeRegistry.processData("Connecting socket to " + param4 + " with timeout " + param1);
        }
        v7.connect(param4, param1);
        if (!(v7 instanceof SSLSocket)) {
            return this.connectToHost(v7, param3.getHost(), param4.getPort(), param6);
        }
        SSLSocket v8 = (SSLSocket)v7;
        this.schemeRegistry.processData("Starting handshake");
        v8.startHandshake();
        this.configureSslSocket(v8, param3.getHost());
        return v7;
    }

    @Override
   public Socket connectToHost(Socket param1, String param2, int param3, HttpContext param4) throws IOException {
      SSLSocket v5 = (SSLSocket)this.secureSocketFactory.createSocket(param1, param2, param3, true);
      if (this.enabledProtocols != null) {
         v5.setEnabledProtocols(this.enabledProtocols);
      } else {
         String[] v6 = v5.getEnabledProtocols();
         ArrayList<String> v7 = new ArrayList<String>(v6.length);

         for (String v10 : v6) {
            if (!v10.startsWith("SSL")) {
               v7.add(v10);
            }
         }

         if (!v7.isEmpty()) {
            v5.setEnabledProtocols(v7.toArray(new String[v7.size()]));
         }
      }

      if (this.enabledCipherSuites != null) {
         v5.setEnabledCipherSuites(this.enabledCipherSuites);
      } else {
         String[] var11 = v5.getEnabledCipherSuites();
         ArrayList<String> var12 = new ArrayList<String>(var11.length);

         for (String var15 : var11) {
            if (!isSecureScheme(var15)) {
               var12.add(var15);
            }
         }

         if (!var12.isEmpty()) {
            v5.setEnabledCipherSuites(var12.toArray(new String[var12.size()]));
         }
      }

      if (this.schemeRegistry.isProcessRunning()) {
         this.schemeRegistry.processData("Enabled protocols: " + Arrays.asList(v5.getEnabledProtocols()));
         this.schemeRegistry.processData("Enabled cipher suites:" + Arrays.asList(v5.getEnabledCipherSuites()));
      }

      this.prepareSocket(v5);
      this.schemeRegistry.processData("Starting handshake");
      v5.startHandshake();
      this.configureSslSocket(v5, param2);
      return v5;
   }

    private final void configureSslSocket(SSLSocket param1, String param2) throws IOException {
        try {
            SSLSession v3 = param1.getSession();
            if (v3 == null) {
                InputStream v41 = param1.getInputStream();
                v41.available();
                v3 = param1.getSession();
                if (v3 == null) {
                    param1.startHandshake();
                    v3 = param1.getSession();
                }
            }
            if (v3 == null) {
                throw new SSLHandshakeException("SSL session not available");
            }
            if (this.schemeRegistry.isProcessRunning()) {
                this.schemeRegistry.processData("Secure session established");
                this.schemeRegistry.processData(" negotiated protocol: " + v3.getProtocol());
                this.schemeRegistry.processData(" negotiated cipher suite: " + v3.getCipherSuite());
                try {
                    Certificate[] v43 = v3.getPeerCertificates();
                    X509Certificate v5 = (X509Certificate)v43[0];
                    X500Principal v6 = v5.getSubjectX500Principal();
                    this.schemeRegistry.processData(" peer principal: " + v6.toString());
                    Collection<List<?>> v7 = v5.getSubjectAlternativeNames();
                    if (v7 != null) {
                        ArrayList<Object> v8 = new ArrayList<Object>();
                        for (List<?> v10 : v7) {
                            if (v10.isEmpty()) continue;
                            v8.add(v10.get(1));
                        }
                        this.schemeRegistry.processData(" peer alternative names: " + v8);
                    }
                    X500Principal v9 = v5.getIssuerX500Principal();
                    this.schemeRegistry.processData(" issuer principal: " + v9.toString());
                    Collection<List<?>> v11 = v5.getIssuerAlternativeNames();
                    if (v11 != null) {
                        ArrayList<Object> v12 = new ArrayList<Object>();
                        for (List<?> v13 : v11) {
                            if (v13.isEmpty()) continue;
                            v12.add(v13.get(1));
                        }
                        this.schemeRegistry.processData(" issuer alternative names: " + v12);
                    }
                }
                catch (Exception v44) {
                }
            }
            if (this.hostnameVerifier.verify(param2, v3)) {
                return;
            }
            Certificate[] v45 = v3.getPeerCertificates();
            X509Certificate v5 = (X509Certificate)v45[0];
            List<TypedStringValue> v6b = DefaultHostnameVerifier.getSubjectAltNames(v5);
            throw new SSLPeerUnverifiedException("Certificate for <" + param2 + "> doesn't match any " + "of the subject alternative names: " + v6b);
        }
        catch (IOException v3b) {
            try {
                param1.close();
            }
            catch (Exception exception) {
            }
            throw v3b;
        }
    }
}

