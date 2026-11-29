package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.CodeSourceIdentity;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.http.server.SslContextFactory;
import java.lang.invoke.LambdaMetafactory;
import java.net.Socket;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import javax.net.ssl.SNIMatcher;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.X509ExtendedKeyManager;

public class SniKeyManager2
extends X509ExtendedKeyManager {
    private static final Logger LOG = ResourceLoader.getLogger(SniKeyManager2.class);
    private final X509ExtendedKeyManager delegate;
    private final SslContextFactory.SniKeyManager sslContextFactory;
    private UnaryOperator<String> aliasMapper = UnaryOperator.identity();

    public SniKeyManager2(X509ExtendedKeyManager param1, SslContextFactory.SniKeyManager param2) {
        this.delegate = param1;
        this.sslContextFactory = Objects.requireNonNull(param2, "SslContextFactory.Server must be provided");
    }

    public UnaryOperator<String> getAliasMapper() {
        return this.aliasMapper;
    }

    @Override
    public String chooseClientAlias(String[] param1, Principal[] param2, Socket param3) {
        return this.delegate.chooseClientAlias(param1, param2, param3);
    }

    @Override
    public String chooseEngineClientAlias(String[] param1, Principal[] param2, SSLEngine param3) {
        return this.delegate.chooseEngineClientAlias(param1, param2, param3);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public String chooseServerAliasBySni(String param1, Principal[] param2, Collection<SNIMatcher> param3, SSLSession param4) {
      var v5 = this.delegate.getServerAliases(param1, param2);
      if (v5 != null && v5.length != 0) {
         var v6 = new LinkedHashMap<String, Object>();
         Arrays.stream(v5).forEach(param2x -> v6.put(this.getAliasMapper().apply(param2x), param2x));
         String v7 = param3 == null
            ? null
            : param3.stream()
               .filter(SslContextFactory.SniHostNameMatcher.class::isInstance)
               .map(SslContextFactory.SniHostNameMatcher.class::cast)
               .findFirst()
               .map(SslContextFactory.SniHostNameMatcher::getHost)
               .orElse(null);

         try {
            var v8 = v6.keySet().stream().map(this.sslContextFactory::getCipherSuite).filter(Objects::nonNull).collect(Collectors.toList());
            var v9 = this.sslContextFactory.getSniKeyManager();
            if (v9 == null) {
               v9 = this.sslContextFactory;
            }

            var v10 = ((SniKeyManager2.SniAliasMatcher)v9).chooseEngineServerAlias(param1, param2, param4, v7, v8);
            if (v10 != null && v10 != "delegate_no_sni_match") {
               var v11 = this.sslContextFactory.getCipherSuite(v10);
               if (v6.containsKey(v10) && v11 != null) {
                  if (param4 != null) {
                     param4.putValue("org.eclipse.jetty.util.ssl.snix509", v11);
                  }

                  var v12 = (String)v6.get(v10);
                  if (LOG.isDebugEnabled()) {
                     LOG.debug("Matched SNI {} with alias {}, certificate {} from aliases {}", v7, v12, v11, v6.keySet());
                  }

                  return v12;
               } else {
                  if (LOG.isDebugEnabled()) {
                     LOG.debug("Invalid X509 match for SNI {}: {}", v7, v10);
                  }

                  return null;
               }
            } else {
               return v10;
            }
         } catch (Throwable var13) {
            if (LOG.isDebugEnabled()) {
               LOG.debugThrowableMessage("Failure matching X509 for SNI " + v7, var13);
            }

            return null;
         }
      } else {
         return null;
      }
   }

    @Override
    public String chooseServerAlias(String param1, Principal[] param2, Socket param3) {
        SSLSocket v4 = (SSLSocket)param3;
        String v5 = param3 == null ? this.chooseServerAliasBySni(param1, param2, Collections.emptyList(), null) : this.chooseServerAliasBySni(param1, param2, v4.getSSLParameters().getSNIMatchers(), v4.getHandshakeSession());
        boolean v6 = v5 == "delegate_no_sni_match";
        if (v6) {
            v5 = this.delegate.chooseServerAlias(param1, param2, param3);
        }
        if (!LOG.isDebugEnabled()) return v5;
        LOG.debug("Chose {} alias={} keyType={} on {}", v6 ? "delegate" : "explicit", String.valueOf(v5), param1, param3);
        return v5;
    }

    @Override
    public String chooseEngineServerAlias(String param1, Principal[] param2, SSLEngine param3) {
        String v4 = param3 == null ? this.chooseServerAliasBySni(param1, param2, Collections.emptyList(), null) : this.chooseServerAliasBySni(param1, param2, param3.getSSLParameters().getSNIMatchers(), param3.getHandshakeSession());
        boolean v5 = v4 == "delegate_no_sni_match";
        if (v5) {
            v4 = this.delegate.chooseEngineServerAlias(param1, param2, param3);
        }
        if (!LOG.isDebugEnabled()) return v4;
        LOG.debug("Chose {} alias={} keyType={} on {}", v5 ? "delegate" : "explicit", String.valueOf(v4), param1, param3);
        return v4;
    }

    @Override
    public X509Certificate[] getCertificateChain(String param1) {
        return this.delegate.getCertificateChain(param1);
    }

    @Override
    public String[] getClientAliases(String param1, Principal[] param2) {
        return this.delegate.getClientAliases(param1, param2);
    }

    @Override
    public PrivateKey getPrivateKey(String param1) {
        return this.delegate.getPrivateKey(param1);
    }

    @Override
    public String[] getServerAliases(String param1, Principal[] param2) {
        return this.delegate.getServerAliases(param1, param2);
    }

    private final /* synthetic */ void mapAlias(Map param1, String param2) {
        param1.put((String)this.getAliasMapper().apply(param2), param2);
    }

    @FunctionalInterface
    public static interface SniAliasMatcher {
        public String chooseEngineServerAlias(String var1, Principal[] var2, SSLSession var3, String var4, Collection<CodeSourceIdentity> var5) throws SSLHandshakeException;
    }
}
