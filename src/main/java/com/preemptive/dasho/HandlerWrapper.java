package com.preemptive.dasho;

import com.preemptive.dasho.AbstractComponent;
import com.preemptive.dasho.FilterChainHandler;
import com.preemptive.dasho.HandlerContainer;
import com.preemptive.dasho.Request;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject(value="Handler wrapping another Handler")
public class HandlerWrapper
extends AbstractComponent {
    public FilterChainHandler handler;

    @ManagedAttribute(value="Wrapped Handler", readonly=true)
    public FilterChainHandler getHandler() {
        return this.handler;
    }

    @Override
    public FilterChainHandler[] getHandlers() {
        if (this.handler == null) {
            return new FilterChainHandler[0];
        }
        return new FilterChainHandler[]{this.handler};
    }

    public void addServletMapping(FilterChainHandler param1) {
        if (this.isStarted()) {
            throw new IllegalStateException("STARTED");
        }
        if (param1 == this || param1 instanceof HandlerContainer && Arrays.asList(((HandlerContainer)((Object)param1)).getChildHandlers()).contains(this)) {
            throw new IllegalStateException("setHandler loop");
        }
        if (param1 != null) {
            param1.setServer(this.getWebSocketHandler());
        }
        FilterChainHandler v2 = this.handler;
        this.handler = param1;
        this.updateBean(v2, this.handler, true);
    }

    @Override
    public void handle(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        FilterChainHandler v5 = this.handler;
        if (v5 != null) {
            v5.handle(param1, param2, param3, param4);
        }
    }

    @Override
    public void collectComponents(List<FilterChainHandler> param1, Class<?> param2) {
        this.addComponent(this.handler, param1, param2);
    }

    @Override
    public void destroy() {
        if (!this.isStopped()) {
            throw new IllegalStateException("!STOPPED");
        }
        FilterChainHandler v1 = this.getHandler();
        if (v1 != null) {
            this.addServletMapping(null);
            v1.destroy();
        }
        super.destroy();
    }
}

