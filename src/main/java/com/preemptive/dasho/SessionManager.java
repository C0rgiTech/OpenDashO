package com.preemptive.dasho;

import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.ServletAuthenticationException;
import com.preemptive.dasho.SessionValueAccessor;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.WebSession;
import javax.servlet.ServletContext;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

public interface SessionManager {
    public void setSessionIdManager(Config var1);

    public String getPathParameterName();

    public void renewSession(ServletRequest var1);

    public SubjectContext newSession(ServletRequest var1, ServletResponse var2, boolean var3) throws ServletAuthenticationException;

    public boolean validateSession(ServletRequest var1, ServletResponse var2, boolean var3, SubjectContext.AuthenticatedContext var4) throws ServletAuthenticationException;

    public static interface Factory {
        public SessionManager createSessionManager(JettyHttpServer var1, ServletContext var2, Config var3, SessionValueAccessor var4, WebSession var5);
    }

    public static interface Config {
        public String getAuthMethod();

        public String getInitParameter(String var1);

        public WebSession getSessionCache();

        public SessionValueAccessor getAttributes();

        public boolean isAuthenticated();
    }
}

