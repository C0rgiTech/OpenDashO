package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.CloseableBuffer;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpContextWrapper;
import com.preemptive.dasho.HttpInetConnection;
import com.preemptive.dasho.HttpProtocolVersion;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProtocolVersion;
import java.io.IOException;
import java.net.InetAddress;

public class RequestTargetHost
implements ChannelVisitor {
    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        ProtocolVersion v4;
        block7: {
            HostPort2 v6;
            block6: {
                ArgumentAssertions.checkNotNull(param1, "HTTP request");
                HttpContextWrapper v3 = HttpContextWrapper.createlsk(param2);
                v4 = param1.getRequestLine().getProtocolVersion();
                String v5 = param1.getRequestLine().getStatusLine();
                if (v5.equalsIgnoreCase("CONNECT") && v4.isCompatibleWith(HttpProtocolVersion.HTTP_1_0)) {
                    return;
                }
                if (param1.containsHeader("Host")) return;
                v6 = v3.getTargetHost();
                if (v6 != null) break block6;
                CloseableBuffer v7 = v3.getConnection();
                if (v7 instanceof HttpInetConnection) {
                    InetAddress v8 = ((HttpInetConnection)v7).getRemoteAddress();
                    int v9 = ((HttpInetConnection)v7).getRemotePort();
                    if (v8 != null) {
                        v6 = new HostPort2(v8.getHostName(), v9);
                    }
                }
                if (v6 == null) break block7;
            }
            param1.setAttribute("Host", v6.asAuthority());
            return;
        }
        if (!v4.isCompatibleWith(HttpProtocolVersion.HTTP_1_0)) throw new AbstractElement("Target host missing");
    }
}

