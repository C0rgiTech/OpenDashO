package com.preemptive.dasho;

import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.Request;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.ManagedOperation;
import org.eclipse.jetty.util.component.Destroyable;
import org.eclipse.jetty.util.component.LifeCycle;

@ManagedObject(value="Jetty Handler")
public interface FilterChainHandler
extends LifeCycle,
Destroyable {
    public void handle(String var1, Request var2, HttpServletRequest var3, HttpServletResponse var4) throws IOException, ServletException;

    public void setServer(JettyHttpServer var1);

    @ManagedAttribute(value="the jetty server for this handler", readonly=true)
    public JettyHttpServer getWebSocketHandler();

    @Override
    @ManagedOperation(description="destroy associated resources", category="ACTION")
    public void destroy();
}

