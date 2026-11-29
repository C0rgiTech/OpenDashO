package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionHandler;
import com.preemptive.dasho.ApiHandlerProvider;
import com.preemptive.dasho.Authentication;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServletAuthenticationException;
import com.preemptive.dasho.SessionValueAccessor;
import com.preemptive.dasho.StreamRedirector;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.UserPrincipalFormatter;
import com.preemptive.dasho.WebSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import javax.servlet.ServletOutputStream;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.WriteListener;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;

public class ApiRequestHandler
implements SubjectContext.AuthenticatingContext {
    private static final Logger logger = ResourceLoader.getLogger(ApiRequestHandler.class);
    public final AbstractSessionHandler authenticator;
    private Object authenticatorSource;
    public static final HttpServletResponse response = new HttpServletResponse(){

        @Override
        public void addCookie(Cookie param1) {
        }

        @Override
        public void addDateHeader(String param1, long param2) {
        }

        @Override
        public void addHeader(String param1, String param2) {
        }

        @Override
        public void addIntHeader(String param1, int param2) {
        }

        @Override
        public boolean containsHeader(String param1) {
            return false;
        }

        @Override
        public String encodeRedirectURL(String param1) {
            return null;
        }

        @Override
        public String encodeRedirectUrl(String param1) {
            return null;
        }

        @Override
        public String encodeURL(String param1) {
            return null;
        }

        @Override
        public String encodeUrl(String param1) {
            return null;
        }

        @Override
        public void sendError(int param1) throws IOException {
        }

        @Override
        public void sendError(int param1, String param2) throws IOException {
        }

        @Override
        public void sendRedirect(String param1) throws IOException {
        }

        @Override
        public void setDateHeader(String param1, long param2) {
        }

        @Override
        public void setHeader(String param1, String param2) {
        }

        @Override
        public void setIntHeader(String param1, int param2) {
        }

        @Override
        public void setStatus(int param1) {
        }

        @Override
        public void setStatus(int param1, String param2) {
        }

        @Override
        public void flushBuffer() throws IOException {
        }

        @Override
        public int getBufferSize() {
            return 1024;
        }

        @Override
        public String getCharacterEncoding() {
            return null;
        }

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public Locale getLocale() {
            return null;
        }

        @Override
        public ServletOutputStream getOutputStream() throws IOException {
            return outputStream;
        }

        @Override
        public PrintWriter getWriter() throws IOException {
            return StreamRedirector.getWriter();
        }

        @Override
        public boolean isCommitted() {
            return true;
        }

        @Override
        public void reset() {
        }

        @Override
        public void resetBuffer() {
        }

        @Override
        public void setBufferSize(int param1) {
        }

        @Override
        public void setCharacterEncoding(String param1) {
        }

        @Override
        public void setContentLength(int param1) {
        }

        @Override
        public void setContentLengthLong(long param1) {
        }

        @Override
        public void setContentType(String param1) {
        }

        @Override
        public void setLocale(Locale param1) {
        }

        @Override
        public Collection<String> getHeaderNames() {
            return Collections.emptyList();
        }

        @Override
        public String getHeader(String param1) {
            return null;
        }

        @Override
        public Collection<String> getHeaders(String param1) {
            return Collections.emptyList();
        }

        @Override
        public int getStatus() {
            return 0;
        }
    };
    private static ServletOutputStream outputStream = new ServletOutputStream(){

        @Override
        public void write(int param1) throws IOException {
        }

        @Override
        public void print(String param1) throws IOException {
        }

        @Override
        public void println(String param1) throws IOException {
        }

        @Override
        public void setWriteListener(WriteListener param1) {
        }

        @Override
        public boolean isReady() {
            return false;
        }
    };

    public ApiRequestHandler(AbstractSessionHandler param1) {
        if (param1 == null) {
            throw new NullPointerException("No Authenticator");
        }
        this.authenticator = param1;
    }

    @Override
    public SubjectContext handleRequest(ServletRequest param1) {
        try {
            SubjectContext v2 = this.authenticator.newSession(param1, response, true);
            if (v2 == null) return this;
            if (!(v2 instanceof SubjectContext.AuthenticatedContext)) return this;
            if (v2 instanceof SubjectContext.EmptyContext) return this;
            WebSession v3 = this.authenticator.getSessionManager();
            SessionValueAccessor v4 = v3.getAttributes();
            if (v4 != null) {
                this.authenticatorSource = v4.resolveValue(((SubjectContext.AuthenticatedContext)v2).getSessionContext());
            }
            return v2;
        }
        catch (ServletAuthenticationException v2) {
            logger.debugThrowable(v2);
            return this;
        }
    }

    @Override
    public SubjectContext authenticate(ServletRequest param1, ServletResponse param2) {
        try {
            WebSession v3 = this.authenticator.getSessionManager();
            SessionValueAccessor v4 = v3.getAttributes();
            SubjectContext v5 = this.authenticator.newSession(param1, param2, true);
            if (v5 instanceof SubjectContext.AuthenticatedContext && v4 != null) {
                this.authenticatorSource = v4.resolveValue(((SubjectContext.AuthenticatedContext)v5).getSessionContext());
            }
            return v5;
        }
        catch (ServletAuthenticationException v3) {
            logger.debugThrowable(v3);
            return this;
        }
    }

    @Override
    public SubjectContext handleWithMessage(String param1, Object param2, ServletRequest param3) {
        if (param1 == null) {
            return null;
        }
        CredentialsProvider2 v4 = this.authenticator.createSession(param1, param2, param3);
        if (v4 == null) {
            return null;
        }
        SessionValueAccessor v5 = this.authenticator.getSessionManager().getAttributes();
        UserPrincipalFormatter v6 = new UserPrincipalFormatter("API", v4);
        if (v5 != null) {
            this.authenticatorSource = v5.resolveValue(v4);
        }
        return v6;
    }

    @Override
    public SubjectContext handleAuthenticated(ServletRequest param1) {
        Authentication v2 = Authentication.getAuth();
        if (v2 != null) {
            v2.setConfiguration(null);
            if (this.authenticator instanceof AbstractSessionHandler) {
                this.authenticator.checkRequestedSessionId(param1);
                return new ApiHandlerProvider(this.authenticator);
            }
        }
        return null;
    }

    public Object getAuthenticator() {
        return this.authenticatorSource;
    }

    public static boolean isOutputAllowed(HttpServletResponse param0) {
        if (param0 != response) return false;
        return true;
    }
}

