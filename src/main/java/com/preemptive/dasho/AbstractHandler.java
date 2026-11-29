package com.preemptive.dasho;

import com.preemptive.dasho.FilterChainHandler;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.ContainerLifeCycle;

@ManagedObject(value="Jetty Handler")
public abstract class AbstractHandler
extends ContainerLifeCycle
implements FilterChainHandler {
    private static final Logger server = ResourceLoader.getLogger(AbstractHandler.class);
    private JettyHttpServer lifeCycleListener;

    @Override
    public abstract void handle(String var1, Request var2, HttpServletRequest var3, HttpServletResponse var4) throws IOException, ServletException;

    @Override
    public void doStart() throws Exception {
        if (server.isDebugEnabled()) {
            server.debug("starting {}", this);
        }
        if (this.lifeCycleListener == null) {
            server.debug2("No Server set for {}", this);
        }
        super.doStart();
    }

    @Override
    public void doStop22() throws Exception {
        if (server.isDebugEnabled()) {
            server.debug("stopping {}", this);
        }
        super.doStop22();
    }

    @Override
    public void setServer(JettyHttpServer param1) {
        if (this.lifeCycleListener == param1) {
            return;
        }
        if (!this.isStarted()) {
            this.lifeCycleListener = param1;
            return;
        }
        throw new IllegalStateException("STARTED");
    }

    @Override
    public JettyHttpServer getWebSocketHandler() {
        return this.lifeCycleListener;
    }

    @Override
    public void destroy() {
        if (!this.isStopped()) {
            throw new IllegalStateException("!STOPPED");
        }
        super.destroy();
    }
}

