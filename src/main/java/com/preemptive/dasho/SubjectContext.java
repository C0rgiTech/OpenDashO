package com.preemptive.dasho;

import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.WrappedServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface SubjectContext {
    public static final SubjectContext ANONYMOUS = null;
    public static final SubjectContext REMEMBERED = null;
    public static final SubjectContext AUTHENTICATED = null;
    public static final SubjectContext GUEST = null;

    public static interface LoginContext
    extends LoginContextProvider {
    }

    public static interface EmptyContext
    extends SubjectContext {
    }

    public static interface AuthenticatingContext
    extends LoginContextProvider,
    LogoutContextProvider {
        public SubjectContext handleRequest(ServletRequest var1);

        public SubjectContext authenticate(ServletRequest var1, ServletResponse var2);
    }

    public static interface LogoutContextProvider
    extends SubjectContext {
        public SubjectContext handleAuthenticated(ServletRequest var1);
    }

    public static interface LoginContextProvider
    extends SubjectContext {
        public SubjectContext handleWithMessage(String var1, Object var2, ServletRequest var3);
    }

    public static interface RequestContext
    extends SubjectContext {
        public HttpServletRequest getRequest();

        public HttpServletResponse getResponse();
    }

    public static interface AuthenticatedContext
    extends LogoutContextProvider {
        public String getAuthType();

        public CredentialsProvider2 getSessionContext();

        public boolean hasRole(CredentialsProvider2.AuthScope var1, String var2);
    }

    public static class SessionContext
    extends WrappedServletException {
        public SessionContext(String param1) {
            super(param1);
        }
    }
}

