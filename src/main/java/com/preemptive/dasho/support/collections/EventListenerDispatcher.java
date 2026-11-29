package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.bytecode.model.AnnotationOrigin;
import com.preemptive.dasho.support.http.server.ContainerLifeCycle;
import com.preemptive.dasho.support.http.server.ContextHandler;
import java.util.EventListener;

public class EventListenerDispatcher
extends ContainerLifeCycle<EventListener> {
    private EventListener pendingListener;

    public EventListenerDispatcher() {
        this(AnnotationOrigin.EMBEDDED);
    }

    public EventListenerDispatcher(AnnotationOrigin param1) {
        super(param1);
    }

    public void addListener(EventListener param1) {
        this.setServlet(param1);
    }

    @Override
    public void doStart() throws Exception {
        super.doStart();
        if (!EventListener.class.isAssignableFrom(this.getBeanClass())) {
            String v1 = this.getBeanClass() + " is not a java.util.EventListener";
            super.stop();
            throw new IllegalStateException(v1);
        }
        ContextHandler v1 = null;
        if (this.getBeans() != null) {
            v1 = this.getBeans().getSecurityHandler();
        }
        if (v1 == null && ContextHandler.getCurrentContext() != null) {
            v1 = ContextHandler.getCurrentContext().getContextHandler();
        }
        if (v1 == null) {
            throw new IllegalStateException("No Context");
        }
        this.pendingListener = (EventListener)this.collectBeans();
        if (this.pendingListener == null) {
            this.pendingListener = v1.getServletContext().createListener(this.getBeanClass());
            this.pendingListener = (EventListener)this.updateBean(this.pendingListener, ListenerWrapper.class, ListenerWrapper::wrapListener);
        }
        v1.addEventListener(this.pendingListener);
    }

    @Override
    public void doStop22() throws Exception {
        super.doStop22();
        if (this.pendingListener == null) return;
        try {
            ContextHandler v1 = ContextHandler.getCurrentContext().getContextHandler();
            if (v1 != null) {
                v1.removeEventListener(this.pendingListener);
            }
            this.getBeans().addEventListener((EventListener)this.removeBean(this.pendingListener));
            return;
        }
        finally {
            this.pendingListener = null;
        }
    }

    @Override
    public String toString() {
        return String.format("%s@%x{src=%s}", this.toString(), this.hashCode(), this.getBeansLock());
    }

    public static interface ListenerWrapper {
        public EventListener wrapListener(EventListener var1);
    }
}
