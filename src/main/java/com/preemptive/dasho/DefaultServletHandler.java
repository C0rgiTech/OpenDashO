package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionHandler;
import com.preemptive.dasho.ApiRequestHandler;
import com.preemptive.dasho.ServletAuthenticationException;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.UserPrincipalFormatter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.http.HttpHeader;
import java.io.IOException;

public class DefaultServletHandler
extends AbstractSessionHandler {
    private Charset charset;

    public Charset getCharset() {
        return this.charset;
    }

    @Override
    public String getPathParameterName() {
        return "BASIC";
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public SubjectContext newSession(ServletRequest param1, ServletResponse param2, boolean param3) throws ServletAuthenticationException {
      var v4 = (HttpServletRequest)param1;
      var v5 = (HttpServletResponse)param2;
      var v6 = v4.getHeader(HttpHeader.AUTHORIZATION.getHeaderName());

      try {
         if (!param3) {
            return new ApiRequestHandler(this);
         } else {
            if (v6 != null) {
               var v7 = v6.indexOf(32);
               if (v7 > 0) {
                  var v8 = v6.substring(0, v7);
                  if ("basic".equalsIgnoreCase(v8)) {
                     v6 = v6.substring(v7 + 1);
                     var v9 = this.getCharset();
                     if (v9 == null) {
                        v9 = StandardCharsets.ISO_8859_1;
                     }

                     v6 = new String(java.util.Base64.getDecoder().decode(v6), v9);
                     int v10 = v6.indexOf(58);
                     if (v10 > 0) {
                        var v11 = v6.substring(0, v10);
                        var v12 = v6.substring(v10 + 1);
                        var v13 = this.createSession(v11, v12, v4);
                        if (v13 != null) {
                           return new UserPrincipalFormatter(this.getPathParameterName(), v13);
                        }
                     }
                  }
               }
            }

            if (ApiRequestHandler.isOutputAllowed(v5)) {
               return null;
            } else {
               var var17 = "basic realm=\"" + this.loginService.getId() + "\"";
               var var18 = this.getCharset();
               if (var18 != null) {
                  var17 = var17 + ", charset=\"" + var18.name() + "\"";
               }

               v5.setHeader(HttpHeader.WWW_AUTHENTICATE.getHeaderName(), var17);
               v5.sendError(401);
               return null;
            }
         }
      } catch (IOException var14) {
         throw new ServletAuthenticationException(var14);
      }
   }

    @Override
    public boolean validateSession(ServletRequest param1, ServletResponse param2, boolean param3, SubjectContext.AuthenticatedContext param4) throws ServletAuthenticationException {
        return true;
    }
}

