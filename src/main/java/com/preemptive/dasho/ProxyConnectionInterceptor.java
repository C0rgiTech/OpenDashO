package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.ConnectionEndpoint;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;

public class ProxyConnectionInterceptor
implements ChannelVisitor {
    private final ProgressEventListener httpContext = TypeResolverRegistry.getResolver(this.getClass());

    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        String v3 = param1.getRequestLine().getStatusLine();
        if (v3.equalsIgnoreCase("CONNECT")) {
            param1.addAttribute("Proxy-Connection", "Keep-Alive");
            return;
        }
        RequestConfig v4 = RequestConfig.adapt(param2);
        ConnectionEndpoint v5 = v4.getRoute();
        if (v5 == null) {
            this.httpContext.processData("Connection route not set in the context");
            return;
        }
        if ((v5.getPort() == 1 || v5.isSecure()) && !param1.containsHeader("Connection")) {
            param1.setAttribute("Connection", "Keep-Alive");
        }
        if (v5.getPort() != 2) return;
        if (v5.isSecure()) return;
        if (param1.containsHeader("Proxy-Connection")) return;
        param1.setAttribute("Proxy-Connection", "Keep-Alive");
    }
}

