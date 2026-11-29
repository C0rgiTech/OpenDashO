package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionHandler;
import com.preemptive.dasho.ApiRequestHandler;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MultiValueMap;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServletAuthenticationException;
import com.preemptive.dasho.SessionAccessor;
import com.preemptive.dasho.SessionManager;
import com.preemptive.dasho.StringCache;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.URIUtil;
import com.preemptive.dasho.UserPrincipalFormatter;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import javax.servlet.http.HttpSession;
import org.eclipse.jetty.http.HttpHeader;

public class FormAuthenticator
extends AbstractSessionHandler {
    private static final Logger loginService = ResourceLoader.getLogger(FormAuthenticator.class);
    private String loginPage;
    private String errorPage;
    private String dispatchMode;
    private String formOnly;
    private boolean sessionRenewal;
    private boolean authenticator;

    @Override
    public void setSessionIdManager(SessionManager.Config param1) {
        String v4;
        String v3;
        super.setSessionIdManager(param1);
        String v2 = param1.getInitParameter("org.eclipse.jetty.security.form_login_page");
        if (v2 != null) {
            this.setLoginPage(v2);
        }
        if ((v3 = param1.getInitParameter("org.eclipse.jetty.security.form_error_page")) != null) {
            this.setErrorPage(v3);
        }
        this.sessionRenewal = (v4 = param1.getInitParameter("org.eclipse.jetty.security.dispatch")) == null ? this.sessionRenewal : Boolean.parseBoolean(v4);
    }

    @Override
    public String getPathParameterName() {
        return "FORM";
    }

    private final void setLoginPage(String param1) {
        if (!param1.startsWith("/")) {
            loginService.debug2("form-login-page must start with /", new Object[0]);
            param1 = "/" + param1;
        }
        this.dispatchMode = param1;
        this.formOnly = param1;
        if (this.formOnly.indexOf(63) <= 0) return;
        this.formOnly = this.formOnly.substring(0, this.formOnly.indexOf(63));
    }

    private final void setErrorPage(String param1) {
        if (param1 == null || param1.trim().length() == 0) {
            this.errorPage = null;
            this.loginPage = null;
        } else {
            if (!param1.startsWith("/")) {
                loginService.debug2("form-error-page must start with /", new Object[0]);
                param1 = "/" + param1;
            }
            this.loginPage = param1;
            this.errorPage = param1;
            if (this.errorPage.indexOf(63) > 0) {
                this.errorPage = this.errorPage.substring(0, this.errorPage.indexOf(63));
            }
        }
    }

    @Override
    public CredentialsProvider2 createSession(String param1, Object param2, ServletRequest param3) {
        CredentialsProvider2 v4 = super.createSession(param1, param2, param3);
        if (v4 != null) {
            HttpSession v5 = ((HttpServletRequest)param3).getSession(true);
            SessionAccessor v6 = new SessionAccessor(this.getPathParameterName(), v4, param2);
            v5.setAttribute("org.eclipse.jetty.security.UserIdentity", v6);
        }
        return v4;
    }

    @Override
    public void checkRequestedSessionId(ServletRequest param1) {
        super.checkRequestedSessionId(param1);
        HttpServletRequest v2 = (HttpServletRequest)param1;
        HttpSession v3 = v2.getSession(false);
        if (v3 == null) {
            return;
        }
        v3.removeAttribute("org.eclipse.jetty.security.UserIdentity");
    }

    @Override
    public void renewSession(ServletRequest param1) {
        HttpServletRequest v2 = (HttpServletRequest)param1;
        HttpSession v3 = v2.getSession(false);
        if (v3 == null) return;
        if (v3.getAttribute("org.eclipse.jetty.security.UserIdentity") == null) {
            return;
        }
        String v4 = (String)v3.getAttribute("org.eclipse.jetty.security.form_URI");
        if (v4 == null) return;
        if (v4.length() == 0) {
            return;
        }
        String v5 = (String)v3.getAttribute("org.eclipse.jetty.security.form_METHOD");
        if (v5 == null) return;
        if (v5.length() == 0) {
            return;
        }
        StringBuffer v6 = v2.getRequestURL();
        if (v2.getQueryString() != null) {
            v6.append("?").append(v2.getQueryString());
        }
        if (!v4.equals(v6.toString())) {
            return;
        }
        if (loginService.isDebugEnabled()) {
            loginService.debug("Restoring original method {} for {} with method {}", v5, v4, v2.getMethod());
        }
        Request v7 = Request.wrapRequest(param1);
        v7.setQueryString(v5);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public SubjectContext newSession(ServletRequest param1, ServletResponse param2, boolean param3) throws ServletAuthenticationException {
        HttpSession v9222;
        HttpResponse2 v7;
        Request v6;
        HttpServletResponse v5;
        HttpServletRequest v4;
        block32: {
            block31: {
                v4 = (HttpServletRequest)param1;
                v5 = (HttpServletResponse)param2;
                v6 = Request.wrapRequest(v4);
                v7 = v6.getHttpVersion();
                String v8 = v4.getRequestURI();
                if (v8 == null) {
                    v8 = "/";
                }
                if (!(param3 |= this.isLoginRequest(v8))) {
                    return new ApiRequestHandler(this);
                }
                if (this.isErrorRequest(URIUtil.addPaths(v4.getServletPath(), v4.getPathInfo())) && !ApiRequestHandler.isOutputAllowed(v5)) {
                    return new ApiRequestHandler(this);
                }
                if (this.isLoginRequest(v8)) {
                     try {
                       String v9222name = v4.getParameter("j_username");
                     String v10 = v4.getParameter("j_password");
                       CredentialsProvider2 v11 = this.createSession(v9222name, v10, v4);
                       loginService.debug("jsecuritycheck {} {}", v9222name, v11);
                       HttpSession v12 = v4.getSession(false);
                       if (v11 != null) {
                           synchronized (v12) {
                               String v14 = (String)v12.getAttribute("org.eclipse.jetty.security.form_URI");
                               if ((v14 == null || v14.length() == 0) && (v14 = v4.getContextPath()).length() == 0) {
                                   v14 = "/";
                               }
                               FormUserAuthentication v15 = new FormUserAuthentication(this.getPathParameterName(), v11);
                               // ** MonitorExit[v13] (shouldn't be in output)
                               loginService.debug("authenticated {}->{}", v15, v14);
                               v5.setContentLength(0);
                               v7.sendRedirectForVersion(v5.encodeRedirectURL(v14), true);
                               return v15;
                           }
                       }
                       if (loginService.isDebugEnabled()) {
                           loginService.debug("Form authentication FAILED for " + StringCache.trimToEmpty(v9222name), new Object[0]);
                       }
                       if (this.loginPage != null) {
                           if (this.sessionRenewal) {
                               loginService.debug("auth failed {}=={}", v9222name, this.loginPage);
                               RequestDispatcher v14 = v4.getRequestDispatcher(this.loginPage);
                               v5.setHeader(HttpHeader.CACHE_CONTROL.getHeaderName(), HttpHeaderValue.NO_CACHE.asString());
                               v5.setDateHeader(HttpHeader.EXPIRES.getHeaderName(), 1L);
                               v14.forward(new FormLoginRequest(v4), new FormLoginResponse(v5));
                               return null;
                           } else {
                               loginService.debug("auth failed {}->{}", v9222name, this.loginPage);
                               v7.sendRedirectForVersion(v5.encodeRedirectURL(URIUtil.addPaths(v4.getContextPath(), this.loginPage)), true);
                           }
                           return null;
                       }
                       loginService.debug("auth failed {}->403", v9222name);
                       if (v5 == null) return null;
                       v5.sendError(403);
                       return null;
                     } catch (IOException | ServletException v9224) {
                        throw new ServletAuthenticationException(v9224);
                     }
                }
                v9222 = v4.getSession(false);
                SubjectContext v10 = v9222 == null ? null : (SubjectContext)v9222.getAttribute("org.eclipse.jetty.security.UserIdentity");
                if (v10 == null) break block31;
                if (v10 instanceof SubjectContext.AuthenticatedContext) {
                    loginService.debug("auth revoked {}", v10);
                    v9222.removeAttribute("org.eclipse.jetty.security.UserIdentity");
                    break block31;
                }
                synchronized (v9222) {
                    String v12 = (String)v9222.getAttribute("org.eclipse.jetty.security.form_URI");
                    if (v12 != null) {
                        loginService.debug("auth retry {}->{}", v10, v12);
                        StringBuffer v14 = v4.getRequestURL();
                        if (v4.getQueryString() != null) {
                            v14.append("?").append(v4.getQueryString());
                        }
                        if (v12.equals(v14.toString())) {
                            MultiValueMap v15 = (MultiValueMap)v9222.getAttribute("org.eclipse.jetty.security.form_POST");
                            if (v15 != null) {
                                loginService.debug("auth rePOST {}->{}", v10, v12);
                                v6.setDefaultHeaders(v15);
                            }
                            v9222.removeAttribute("org.eclipse.jetty.security.form_URI");
                            v9222.removeAttribute("org.eclipse.jetty.security.form_METHOD");
                            v9222.removeAttribute("org.eclipse.jetty.security.form_POST");
                        }
                    }
                    // ** MonitorExit[v11] (shouldn't be in output)
                    loginService.debug("auth {}", v10);
                    return v10;
                }
            }
            if (!ApiRequestHandler.isOutputAllowed(v5)) break block32;
            loginService.debug("auth deferred {}", v9222 != null ? v9222.getId() : null);
            return null;
        }
        try {
            block33: {
                v9222 = v9222 != null ? v9222 : v4.getSession(true);
                synchronized (v9222) {
                    if (v9222.getAttribute("org.eclipse.jetty.security.form_URI") == null || this.authenticator) {
                        StringBuffer v12 = v4.getRequestURL();
                        if (v4.getQueryString() != null) {
                            v12.append("?").append(v4.getQueryString());
                        }
                        v9222.setAttribute("org.eclipse.jetty.security.form_URI", v12.toString());
                        v9222.setAttribute("org.eclipse.jetty.security.form_METHOD", v4.getMethod());
                        if (OptionLookup.OptionKind.UNKNOWN.matches(param1.getContentType()) && HttpMethodName.SUBSCRIBE.matchesIgnoreCase(v4.getMethod())) {
                            MultiValueMap<String> v14 = new MultiValueMap<String>();
                            v6.setHeaders(v14);
                            v9222.setAttribute("org.eclipse.jetty.security.form_POST", v14);
                        }
                    }
                    // MONITOREXIT @DISABLED, blocks:[4, 5, 7] lbl101 : MonitorExitStatement: MONITOREXIT : v9
                    if (!this.sessionRenewal) break block33;
                }
                loginService.debug("challenge {}=={}", v9222.getId(), this.dispatchMode);
                RequestDispatcher v11 = v4.getRequestDispatcher(this.dispatchMode);
                v5.setHeader(HttpHeader.CACHE_CONTROL.getHeaderName(), HttpHeaderValue.NO_CACHE.asString());
                v5.setDateHeader(HttpHeader.EXPIRES.getHeaderName(), 1L);
                v11.forward(new FormLoginRequest(v4), new FormLoginResponse(v5));
                return null;
            }
            loginService.debug("challenge {}->{}", v9222.getId(), this.dispatchMode);
            v7.sendRedirectForVersion(v5.encodeRedirectURL(URIUtil.addPaths(v4.getContextPath(), this.dispatchMode)), true);
            return null;
        }
        catch (IOException | ServletException v9223) {
            throw new ServletAuthenticationException(v9223);
        }
    }

    public boolean isLoginRequest(String param1) {
        int v2 = param1.indexOf("/j_security_check");
        if (v2 < 0) {
            return false;
        }
        int v3 = v2 + 17;
        if (v3 == param1.length()) {
            return true;
        }
        char v4 = param1.charAt(v3);
        if (v4 == ';') return true;
        if (v4 == '#') return true;
        if (v4 == '/') return true;
        if (v4 == '?') return true;
        return false;
    }

    public boolean isErrorRequest(String param1) {
        if (param1 == null) return false;
        if (param1.equals(this.errorPage)) return true;
        if (!param1.equals(this.formOnly)) return false;
        return true;
    }

    @Override
    public boolean validateSession(ServletRequest param1, ServletResponse param2, boolean param3, SubjectContext.AuthenticatedContext param4) throws ServletAuthenticationException {
        return true;
    }

    public static class FormUserAuthentication
    extends UserPrincipalFormatter
    implements SubjectContext.EmptyContext {
        public FormUserAuthentication(String param1, CredentialsProvider2 param2) {
            super(param1, param2);
        }

        @Override
        public String toString() {
            return "Form" + super.toString();
        }
    }

    protected static class FormLoginResponse
    extends HttpServletResponseWrapper {
        public FormLoginResponse(HttpServletResponse param1) {
            super(param1);
        }

        @Override
        public void addDateHeader(String param1, long param2) {
            if (this.containsHeader(param1)) {
                super.addDateHeader(param1, param2);
            }
        }

        @Override
        public void addHeader(String param1, String param2) {
            if (this.containsHeader(param1)) {
                super.addHeader(param1, param2);
            }
        }

        @Override
        public void setDateHeader(String param1, long param2) {
            if (this.containsHeader(param1)) {
                super.setDateHeader(param1, param2);
            }
        }

        @Override
        public void setHeader(String param1, String param2) {
            if (this.containsHeader(param1)) {
                super.setHeader(param1, param2);
            }
        }

        @Override
        public boolean containsHeader(String param1) {
            return !HttpHeader.CACHE_CONTROL.isNameMatch(param1) && !HttpHeader.PRAGMA.isNameMatch(param1) && !HttpHeader.ETAG.isNameMatch(param1) && !HttpHeader.EXPIRES.isNameMatch(param1) && !HttpHeader.LAST_MODIFIED.isNameMatch(param1) && !HttpHeader.AGE.isNameMatch(param1);
        }
    }

    protected static class FormLoginRequest
    extends HttpServletRequestWrapper {
        public FormLoginRequest(HttpServletRequest param1) {
            super(param1);
        }

        @Override
        public long getDateHeader(String param1) {
            if (param1.toLowerCase(Locale.ENGLISH).startsWith("if-")) {
                return -1L;
            }
            return super.getDateHeader(param1);
        }

        @Override
        public String getHeader(String param1) {
            if (param1.toLowerCase(Locale.ENGLISH).startsWith("if-")) {
                return null;
            }
            return super.getHeader(param1);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            return Collections.enumeration(Collections.list(super.getHeaderNames()));
        }

        @Override
        public Enumeration<String> getHeaders(String param1) {
            if (param1.toLowerCase(Locale.ENGLISH).startsWith("if-")) {
                return Collections.enumeration(Collections.emptyList());
            }
            return super.getHeaders(param1);
        }
    }
}

