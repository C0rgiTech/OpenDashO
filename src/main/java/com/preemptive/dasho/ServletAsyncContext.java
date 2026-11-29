package com.preemptive.dasho;

import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.JettyRequestState;
import java.io.IOException;
import javax.servlet.AsyncContext;
import javax.servlet.AsyncEvent;
import javax.servlet.AsyncListener;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

public class ServletAsyncContext
implements AsyncContext {
    private final HttpChannel request;
    public volatile JettyRequestState asyncContext;

    public ServletAsyncContext(JettyRequestState param1) {
        this.asyncContext = param1;
        this.request = this.asyncContext.getHttpChannel();
    }

    public final JettyRequestState getAsyncContext() {
        JettyRequestState v1 = this.asyncContext;
        if (v1 == null) {
            throw new IllegalStateException("AsyncContext completed and/or Request lifecycle recycled");
        }
        return v1;
    }

    @Override
    public void addListener(AsyncListener param1, ServletRequest param2, ServletResponse param3) {
        AsyncListenerAdapter v4 = new AsyncListenerAdapter(param1, param2, param3);
        this.getAsyncContext().addAsyncListener(v4);
    }

    @Override
    public void addListener(AsyncListener param1) {
        this.getAsyncContext().addAsyncListener(param1);
    }

    @Override
    public void complete() {
        this.getAsyncContext().dispatchAsync();
    }

    @Override
    public <T extends AsyncListener> T createListener(Class<T> param1) throws ServletException {
        ContextHandler v2 = this.getAsyncContext().getAsyncContext();
        if (v2 != null) {
            return (T)((AsyncListener)v2.getServletContext().createListener(param1));
        }
        try {
            return (T)((AsyncListener)param1.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]));
        }
        catch (Exception v3) {
            throw new ServletException(v3);
        }
    }

    @Override
    public void dispatch() {
        this.getAsyncContext().initAsyncSupport(null, null);
    }

    @Override
    public void dispatch(String param1) {
        this.getAsyncContext().initAsyncSupport(null, param1);
    }

    @Override
    public void dispatch(ServletContext param1, String param2) {
        this.getAsyncContext().initAsyncSupport(param1, param2);
    }

    @Override
    public ServletRequest getRequest() {
        return this.getAsyncContext().getAsyncContextInternal().getSuppliedRequest();
    }

    @Override
    public ServletResponse getResponse() {
        return this.getAsyncContext().getAsyncContextInternal().getSuppliedResponse();
    }

    @Override
    public long getTimeout() {
        return this.getAsyncContext().getAsyncTimeout();
    }

    @Override
    public boolean hasOriginalRequestAndResponse() {
        HttpChannel v1 = this.getAsyncContext().getHttpChannel();
        if (v1.getConnection() != this.getRequest()) return false;
        if (v1.getParser() != this.getResponse()) return false;
        return true;
    }

    @Override
    public void setTimeout(long param1) {
        this.getAsyncContext().setAsyncTimeout(param1);
    }

    @Override
    public void start(final Runnable param1) {
        final HttpChannel v2 = this.getAsyncContext().getHttpChannel();
        v2.execute(new Runnable(){

            @Override
            public void run() {
                ContextHandler.Context v1 = ServletAsyncContext.this.getAsyncContext().getAsyncContextInternal().getSourceContext();
                if (v1 == null) {
                    param1.run();
                    return;
                }
                v1.getContextHandler().runInContext(v2.getConnection(), param1);
            }
        });
    }

    public void complete2() {
        this.asyncContext = null;
    }

    public static class AsyncListenerAdapter
    implements AsyncListener {
        private final AsyncListener listener;
        private final ServletRequest request;
        private final ServletResponse response;

        public AsyncListenerAdapter(AsyncListener param1, ServletRequest param2, ServletResponse param3) {
            this.listener = param1;
            this.request = param2;
            this.response = param3;
        }

        @Override
        public void onTimeout(AsyncEvent param1) throws IOException {
            this.listener.onTimeout(new AsyncEvent(param1.getAsyncContext(), this.request, this.response, param1.getThrowable()));
        }

        @Override
        public void onStartAsync(AsyncEvent param1) throws IOException {
            this.listener.onStartAsync(new AsyncEvent(param1.getAsyncContext(), this.request, this.response, param1.getThrowable()));
        }

        @Override
        public void onError(AsyncEvent param1) throws IOException {
            this.listener.onError(new AsyncEvent(param1.getAsyncContext(), this.request, this.response, param1.getThrowable()));
        }

        @Override
        public void onComplete(AsyncEvent param1) throws IOException {
            this.listener.onComplete(new AsyncEvent(param1.getAsyncContext(), this.request, this.response, param1.getThrowable()));
        }
    }
}

