package com.preemptive.dasho;

import com.preemptive.dasho.HandlerWrapper;
import com.preemptive.dasho.Request;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public abstract class RequestScopeContext
extends HandlerWrapper {
    private static final ThreadLocal<RequestScopeContext> CURRENT_CONTEXT = new ThreadLocal();
    public RequestScopeContext currentRequest;
    public RequestScopeContext previousRequest;

    @Override
    public void doStart() throws Exception {
        block4: {
            try {
                this.currentRequest = CURRENT_CONTEXT.get();
                if (this.currentRequest == null) {
                    CURRENT_CONTEXT.set(this);
                }
                super.doStart();
                this.previousRequest = (RequestScopeContext)this.getComponent(RequestScopeContext.class);
            }
            finally {
                if (this.currentRequest != null) break block4;
            }
            CURRENT_CONTEXT.set(null);
        }
    }

    @Override
    public final void handle(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        if (this.isStarted()) {
            if (this.currentRequest != null) {
                this.handleRequestedSession(param1, param2, param3, param4);
            } else {
                this.handleInvalidSession(param1, param2, param3, param4);
            }
        }
    }

    public void handleInvalidSession(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        this.fireRequestStarted(param1, param2, param3, param4);
    }

    public final void fireRequestStarted(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        if (this.previousRequest != null) {
            this.previousRequest.handleInvalidSession(param1, param2, param3, param4);
            return;
        }
        if (this.currentRequest == null) {
            this.handleRequestedSession(param1, param2, param3, param4);
            return;
        }
        this.currentRequest.handleRequestedSession(param1, param2, param3, param4);
    }

    public abstract void handleRequestedSession(String var1, Request var2, HttpServletRequest var3, HttpServletResponse var4) throws IOException, ServletException;

    public final void fireRequestCompleted(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        if (this.previousRequest == null || this.previousRequest != this.handler) {
            if (this.handler != null) {
                super.handle(param1, param2, param3, param4);
            }
        } else {
            this.previousRequest.handleRequestedSession(param1, param2, param3, param4);
        }
    }
}

