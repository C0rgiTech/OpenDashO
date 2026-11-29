package com.preemptive.dasho;

import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.Session;
import com.preemptive.dasho.SessionManager;
import com.preemptive.dasho.SessionValueAccessor;
import com.preemptive.dasho.WebSession;
import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public abstract class AbstractSessionHandler
implements SessionManager {
    private static final Logger LOG = ResourceLoader.getLogger(AbstractSessionHandler.class);
    public WebSession loginService;
    public SessionValueAccessor identityService;
    private boolean sessionCreatedSecure;

    @Override
    public void renewSession(ServletRequest param1) {
    }

    public CredentialsProvider2 createSession(String param1, Object param2, ServletRequest param3) {
        CredentialsProvider2 v4 = this.loginService.createAttribute(param1, param2, param3);
        if (v4 != null) {
            return v4;
        }
        Request v5 = Request.wrapRequest(param3);
        this.getHttpSession(v5, null);
        return null;
    }

    public void checkRequestedSessionId(ServletRequest param1) {
        HttpServletRequest v2 = (HttpServletRequest)param1;
        HttpSession v3 = v2.getSession(false);
        if (v3 == null) {
            return;
        }
        v3.removeAttribute("org.eclipse.jetty.security.sessionCreatedSecure");
    }

    @Override
    public void setSessionIdManager(SessionManager.Config param1) {
        this.loginService = param1.getSessionCache();
        if (this.loginService == null) {
            throw new IllegalStateException("No LoginService for " + this + " in " + param1);
        }
        this.identityService = param1.getAttributes();
        if (this.identityService != null) {
            this.sessionCreatedSecure = param1.isAuthenticated();
            return;
        }
        throw new IllegalStateException("No IdentityService for " + this + " in " + param1);
    }

    public WebSession getSessionManager() {
        return this.loginService;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public HttpSession getHttpSession(HttpServletRequest param1, HttpServletResponse param2) {
        HttpSession v3 = param1.getSession(false);
        if (!this.sessionCreatedSecure) return v3;
        if (v3 == null) return v3;
        HttpSession v4 = v3;
        synchronized (v4) {
            block8: {
                String v6;
                Session v5;
                block6: {
                    block7: {
                        block5: {
                            if (v3.getAttribute("org.eclipse.jetty.security.sessionCreatedSecure") == Boolean.TRUE) return v3;
                            if (!(v3 instanceof Session)) break block5;
                            v5 = (Session)v3;
                            v6 = v5.getId();
                            v5.accessRequest(param1);
                            v5.setAttribute("org.eclipse.jetty.security.sessionCreatedSecure", Boolean.TRUE);
                            if (!v5.isValid()) break block6;
                            break block7;
                        }
                        LOG.debug2("Unable to renew session " + v3, new Object[0]);
                        break block8;
                    }
                    if (param2 instanceof HttpResponse2) {
                        ((HttpResponse2)param2).replaceCookie(v5.getSessionHandler().changeSessionId(v5, param1.getContextPath(), param1.isSecure()));
                    }
                }
                if (LOG.isDebugEnabled()) {
                    LOG.debug("renew {}->{}", v6, v5.getId());
                }
            }
            return v3;
        }
    }
}

