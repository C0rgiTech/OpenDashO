package com.preemptive.dasho;

import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.JettyRequestState;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.ServletAsyncContext;
import javax.servlet.AsyncContext;
import javax.servlet.AsyncEvent;
import javax.servlet.ServletContext;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

public class AsyncDispatchEvent
extends AsyncEvent
implements Runnable {
    private final ContextHandler.Context contextHolder;
    private final ServletAsyncContext asyncContext;
    private final JettyRequestState asyncListener;
    private ServletContext servletContext;
    private String dispatchPath;
    private volatile ScheduledTaskExecutor.ScheduledTask registration;
    private Throwable throwable;

    public AsyncDispatchEvent(ContextHandler.Context param1, ServletAsyncContext param2, JettyRequestState param3, Request param4, ServletRequest param5, ServletResponse param6) {
        super(null, param5, param6, null);
        this.contextHolder = param1;
        this.asyncContext = param2;
        this.asyncListener = param3;
        param4.clearAttributes();
    }

    public ContextHandler.Context getSourceContext() {
        return this.contextHolder;
    }

    public ServletContext getServletContext() {
        return this.servletContext == null ? this.contextHolder : this.servletContext;
    }

    public String getDispatchPath() {
        return this.dispatchPath;
    }

    public void setRegistration(ScheduledTaskExecutor.ScheduledTask param1) {
        this.registration = param1;
    }

    public boolean isDispatchPending() {
        if (this.registration == null) return false;
        return true;
    }

    public void complete() {
        ScheduledTaskExecutor.ScheduledTask v1 = this.registration;
        this.registration = null;
        if (v1 != null) {
            v1.cancel();
        }
    }

    @Override
    public AsyncContext getAsyncContext() {
        return this.asyncContext;
    }

    @Override
    public Throwable getThrowable() {
        return this.throwable;
    }

    public void setServletContext(ServletContext param1) {
        this.servletContext = param1;
    }

    public void setDispatchPath(String param1) {
        this.dispatchPath = param1;
    }

    public void cancel() {
        this.registration = null;
        this.asyncContext.complete2();
    }

    @Override
    public void run() {
        ScheduledTaskExecutor.ScheduledTask v1 = this.registration;
        this.registration = null;
        if (v1 != null) {
            this.asyncListener.startAsync();
        }
    }

    public void addThrowable(Throwable param1) {
        if (this.throwable == null) {
            this.throwable = param1;
        } else if (param1 != this.throwable) {
            this.throwable.addSuppressed(param1);
        }
    }
}

