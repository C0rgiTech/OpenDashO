package com.preemptive.dasho;

import com.preemptive.dasho.DefaultRoutePlanner;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.SchemePortResolver;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

public class ProxySelectorRoutePlanner
extends DefaultRoutePlanner {
    private final ProxySelector proxySelector;

    public ProxySelectorRoutePlanner(SchemePortResolver param1, ProxySelector param2) {
        super(param1);
        this.proxySelector = param2;
    }

    @Override
    public HostPort2 determineProxy(HostPort2 param1, HttpResponse3 param2, HttpContext param3) throws ParseException {
        URI v4;
        try {
            v4 = new URI(param1.asString());
        }
        catch (URISyntaxException v5) {
            throw new ParseException("Cannot convert host to URI: " + param1, v5);
        }
        ProxySelector v5 = this.proxySelector;
        if (v5 == null) {
            v5 = ProxySelector.getDefault();
        }
        if (v5 == null) {
            return null;
        }
        List<Proxy> v6 = v5.select(v4);
        Proxy v7 = this.selectProxy(v6);
        HostPort2 v8 = null;
        if (v7.type() != Proxy.Type.HTTP) return v8;
        if (!(v7.address() instanceof InetSocketAddress)) {
            throw new ParseException("Unable to handle non-Inet proxy address: " + v7.address());
        }
        InetSocketAddress v9 = (InetSocketAddress)v7.address();
        return new HostPort2(this.getProxyHost(v9), v9.getPort());
    }

    private final String getProxyHost(InetSocketAddress param1) {
        String string;
        if (param1.isUnresolved()) {
            string = param1.getHostName();
            return string;
        }
        string = param1.getAddress().getHostAddress();
        return string;
    }

    private final Proxy selectProxy(List<Proxy> param1) {
        Proxy v2 = null;
        int v3 = 0;
        while (true) {
            if (v2 != null || v3 >= param1.size()) {
                if (v2 != null) break;
                v2 = Proxy.NO_PROXY;
                break;
            }
            Proxy v4 = param1.get(v3);
            switch (v4.type()) {
                case DIRECT: 
                case HTTP: {
                    v2 = v4;
                }
            }
            ++v3;
        }
        return v2;
    }
}

