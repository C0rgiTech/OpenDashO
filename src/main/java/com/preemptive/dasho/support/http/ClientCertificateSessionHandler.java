package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.AbstractResourceHandle;
import com.preemptive.dasho.support.http.server.AbstractSessionHandler;
import com.preemptive.dasho.support.http.server.ApiRequestHandler;
import com.preemptive.dasho.support.crypto.CertificateValidator;
import com.preemptive.dasho.support.crypto.KeyStoreLoader;
import com.preemptive.dasho.support.http.auth.ServletAuthenticationException;
import com.preemptive.dasho.support.http.server.SubjectContext;
import com.preemptive.dasho.support.http.auth.UserPrincipalFormatter;
import java.security.KeyStore;
import java.security.cert.CRL;
import java.security.cert.X509Certificate;
import java.util.Collection;
import java.util.Base64;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.util.security.Password;

public class ClientCertificateSessionHandler
extends AbstractSessionHandler {
    private String storeType;
    private String trustStore;
    private String keyStore = "JKS";
    private transient Password keyStorePassword;
    private boolean keyManagerAlgorithm;
    private String trustManagerAlgorithm;
    private int certificateAlias = -1;
    private boolean clientAuth = false;
    private boolean cipherSuites = false;

    @Override
    public String getPathParameterName() {
        return "CLIENT_CERT";
    }

    @Override
   public SubjectContext newSession(ServletRequest param1, ServletResponse param2, boolean param3) throws ServletAuthenticationException {
      if (!param3) {
         return new ApiRequestHandler(this);
      } else {
         var v4 = (HttpServletRequest)param1;
         var v5 = (HttpServletResponse)param2;
         var v6 = (X509Certificate[])v4.getAttribute("javax.servlet.request.X509Certificate");

         try {
            if (v6 != null && v6.length > 0) {
               if (this.keyManagerAlgorithm) {
                  KeyStore v7 = this.loadKeyStore(
                     this.storeType, this.keyStore, this.trustStore, this.keyStorePassword == null ? null : this.keyStorePassword.toString()
                  );
                  Collection<? extends CRL> v8 = this.getAliases(this.trustManagerAlgorithm);
                  CertificateValidator v9 = new CertificateValidator(v7, v8);
                  v9.validateChain(v6);
               }

               for (X509Certificate v10 : v6) {
                  if (v10 != null) {
                     var v11 = v10.getSubjectDN();
                     if (v11 == null) {
                        v11 = v10.getIssuerDN();
                     }

                     var v12 = v11 == null ? "clientcert" : v11.getName();
                     var v13 = java.util.Base64.getEncoder().encodeToString(v10.getSignature()).toCharArray();
                     var v14 = this.createSession(v12, v13, param1);
                     if (v14 != null) {
                        return new UserPrincipalFormatter(this.getPathParameterName(), v14);
                     }
                  }
               }
            }

            if (!ApiRequestHandler.isOutputAllowed(v5)) {
               v5.sendError(403);
               return null;
            } else {
               return null;
            }
         } catch (Exception var15) {
            throw new ServletAuthenticationException(var15.getMessage());
         }
      }
   }

    public KeyStore loadKeyStore(String param1, String param2, String param3, String param4) throws Exception {
        return KeyStoreLoader.loadKeyStore(AbstractResourceHandle.fromPath(param1), param2, param3, param4);
    }

    public Collection<? extends CRL> getAliases(String param1) throws Exception {
        return KeyStoreLoader.getAliases(param1);
    }

    @Override
    public boolean validateSession(ServletRequest param1, ServletResponse param2, boolean param3, SubjectContext.AuthenticatedContext param4) throws ServletAuthenticationException {
        return true;
    }
}
