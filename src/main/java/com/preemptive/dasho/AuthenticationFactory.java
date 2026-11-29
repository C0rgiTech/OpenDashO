package com.preemptive.dasho;

import com.preemptive.dasho.ClientCertificateSessionHandler;
import com.preemptive.dasho.DefaultServletHandler;
import com.preemptive.dasho.DigestAuthenticator;
import com.preemptive.dasho.FormAuthenticator;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.SessionManager;
import com.preemptive.dasho.SessionValueAccessor;
import com.preemptive.dasho.SpnegoLoginService;
import com.preemptive.dasho.WebSession;
import javax.servlet.ServletContext;

public class AuthenticationFactory
implements SessionManager.Factory {
    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
    @Override
   public SessionManager createSessionManager(
      JettyHttpServer param1, ServletContext param2, SessionManager.Config param3, SessionValueAccessor param4, WebSession param5
   ) {
      var v6 = param3.getAuthMethod();
      Object v7 = null;
      if ("BASIC".equalsIgnoreCase(v6)) {
         v7 = new DefaultServletHandler();
      } else if ("DIGEST".equalsIgnoreCase(v6)) {
         v7 = new DigestAuthenticator();
      } else if ("FORM".equalsIgnoreCase(v6)) {
         v7 = new FormAuthenticator();
      } else if ("SPNEGO".equalsIgnoreCase(v6)) {
         v7 = new SpnegoLoginService();
      } else if ("NEGOTIATE".equalsIgnoreCase(v6)) {
         v7 = new SpnegoLoginService("NEGOTIATE");
      }

      if ("CLIENT_CERT".equalsIgnoreCase(v6) || "CLIENT-CERT".equalsIgnoreCase(v6)) {
         v7 = new ClientCertificateSessionHandler();
      }

      return (SessionManager)v7;
   }
}

