package com.preemptive.dasho;

import com.preemptive.dasho.FilterHolder;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.SecurityFilter;
import com.preemptive.dasho.ServletContextHandler2;
import com.preemptive.dasho.ServletHolder;
import com.preemptive.dasho.StringMessageListener;
import com.preemptive.dasho.TemplateResponseHandler;
import java.net.InetSocketAddress;
import java.util.EnumSet;
import javax.servlet.DispatcherType;

public class ActivationServer {
    private final JettyHttpServer server;

    public ActivationServer(int param1, StringMessageListener<String> param2) {
        ResourceLoader.getProperties().setProperty("org.eclipse.jetty.LEVEL", "OFF");
        ResourceLoader.getProperties().setProperty("a.LEVEL", "OFF");
        ResourceLoader.getProperties().setProperty("org.eclipse.jetty.util.log.announce", "false");
        ResourceLoader.getProperties().setProperty("a.announce", "false");
        ResourceLoader.getLog().setDebugEnabled(false);
        this.server = new JettyHttpServer(new InetSocketAddress("127.0.0.1", param1));
        ServletContextHandler2 v3 = new ServletContextHandler2(1);
        v3.setContextPath("/");
        FilterHolder v4 = new FilterHolder();
        v4.setInitParameter("allowedOrigins", "*");
        SecurityFilter v5 = new SecurityFilter();
        v4.setFilterInstance(v5);
        v3.addServletInstance(v4, "/activate-response", EnumSet.of(DispatcherType.REQUEST));
        ServletHolder v6 = new ServletHolder();
        v6.setServlet(new TemplateResponseHandler(param2));
        v3.addServlet(v6, "/");
        this.server.addServletMapping(v3);
    }

    public void startServer() throws Exception {
        this.server.start();
        this.server.dump();
    }

    public void stopServer() throws Exception {
        this.server.stop();
    }
}

