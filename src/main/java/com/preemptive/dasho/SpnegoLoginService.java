package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionHandler;
import com.preemptive.dasho.ApiRequestHandler;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServletAuthenticationException;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.UserPrincipalFormatter;
import java.io.IOException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.http.HttpHeader;

@Deprecated
public class SpnegoLoginService
extends AbstractSessionHandler {
    private static final Logger LOG = ResourceLoader.getLogger(SpnegoLoginService.class);
    private String serviceName = "SPNEGO";

    public SpnegoLoginService() {
    }

    public SpnegoLoginService(String param1) {
        this.serviceName = param1;
    }

    @Override
    public String getPathParameterName() {
        return this.serviceName;
    }

    @Override
    public SubjectContext newSession(ServletRequest param1, ServletResponse param2, boolean param3) throws ServletAuthenticationException {
        HttpServletResponse v5;
        block4: {
            String v102;
            CredentialsProvider2 v9;
            HttpServletRequest v4 = (HttpServletRequest)param1;
            v5 = (HttpServletResponse)param2;
            String v6 = v4.getHeader(HttpHeader.AUTHORIZATION.getHeaderName());
            String v7 = this.stripScheme(v6);
            if (!param3) return new ApiRequestHandler(this);
            if (v6 != null && this.isNegotiateScheme(v7) && (v9 = this.createSession(null, v102 = v6.substring(10), param1)) != null) {
                return new UserPrincipalFormatter(this.getPathParameterName(), v9);
            }
            if (!ApiRequestHandler.isOutputAllowed(v5)) break block4;
            return null;
        }
        LOG.debug("Sending challenge", new Object[0]);
        v5.setHeader(HttpHeader.WWW_AUTHENTICATE.getHeaderName(), HttpHeader.NEGOTIATE.getHeaderName());
        try {
            v5.sendError(401);
        }
        catch (IOException v6) {
        }
        return null;
    }

    public final String stripScheme(String param1) {
        if (param1 == null || param1.isEmpty()) {
            return "";
        }
        String v2 = param1.trim();
        int v3 = v2.indexOf(32);
        if (v3 > 0) {
            return v2.substring(0, v3);
        }
        return v2;
    }

    public final boolean isNegotiateScheme(String param1) {
        if (param1 == null || param1.length() != HttpHeader.NEGOTIATE.getHeaderName().length()) {
            return false;
        }
        return param1.equalsIgnoreCase(HttpHeader.NEGOTIATE.getHeaderName());
    }

    @Override
    public boolean validateSession(ServletRequest param1, ServletResponse param2, boolean param3, SubjectContext.AuthenticatedContext param4) throws ServletAuthenticationException {
        return true;
    }
}

