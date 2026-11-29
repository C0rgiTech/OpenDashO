package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ConnectionEndpoint;
import com.preemptive.dasho.HashCodeHelper;
import com.preemptive.dasho.HostPort2;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class HttpRouteImpl
implements ConnectionEndpoint,
Cloneable {
    private final HostPort2 targetHost;
    private final InetAddress localAddress;
    private final List<HostPort2> layers;
    private final ConnectionEndpoint.AddressType tunnelledState;
    private final ConnectionEndpoint.ConnectionKind layeredState;
    private final boolean secure;

    private HttpRouteImpl(HostPort2 param1, InetAddress param2, List<HostPort2> param3, boolean param4, ConnectionEndpoint.AddressType param5, ConnectionEndpoint.ConnectionKind param6) {
        ArgumentAssertions.checkNotNull(param1, "Target host");
        this.targetHost = HttpRouteImpl.withHost(param1);
        this.localAddress = param2;
        this.layers = param3 != null && !param3.isEmpty() ? new ArrayList<HostPort2>(param3) : null;
        if (param5 == ConnectionEndpoint.AddressType.TUNNELLED) {
            ArgumentAssertions.checkState(this.layers != null, "Proxy required if tunnelled");
        }
        this.secure = param4;
        this.tunnelledState = param5 != null ? param5 : ConnectionEndpoint.AddressType.PLAIN;
        this.layeredState = param6 != null ? param6 : ConnectionEndpoint.ConnectionKind.PLAIN;
    }

    private static int resolvePort(String param0) {
        if ("http".equalsIgnoreCase(param0)) {
            return 80;
        }
        if (!"https".equalsIgnoreCase(param0)) {
            return -1;
        }
        return 443;
    }

    private static HostPort2 withHost(HostPort2 param0) {
        HostPort2 hostPort2;
        if (param0.getPort() >= 0) {
            return param0;
        }
        InetAddress v1 = param0.getAddress();
        String v2 = param0.getScheme();
        if (v1 != null) {
            hostPort2 = new HostPort2(v1, HttpRouteImpl.resolvePort(v2), v2);
            return hostPort2;
        }
        hostPort2 = new HostPort2(param0.getHost(), HttpRouteImpl.resolvePort(v2), v2);
        return hostPort2;
    }

    public HttpRouteImpl(HostPort2 param1, InetAddress param2, HostPort2[] param3, boolean param4, ConnectionEndpoint.AddressType param5, ConnectionEndpoint.ConnectionKind param6) {
        this(param1, param2, param3 != null ? Arrays.asList(param3) : null, param4, param5, param6);
    }

    public HttpRouteImpl(HostPort2 param1, InetAddress param2, boolean param3) {
        this(param1, param2, Collections.emptyList(), param3, ConnectionEndpoint.AddressType.PLAIN, ConnectionEndpoint.ConnectionKind.PLAIN);
    }

    public HttpRouteImpl(HostPort2 param1, InetAddress param2, HostPort2 param3, boolean param4) {
        this(param1, param2, Collections.singletonList(ArgumentAssertions.checkNotNull(param3, "Proxy host")), param4, param4 ? ConnectionEndpoint.AddressType.TUNNELLED : ConnectionEndpoint.AddressType.PLAIN, param4 ? ConnectionEndpoint.ConnectionKind.LAYERED : ConnectionEndpoint.ConnectionKind.PLAIN);
    }

    @Override
    public HostPort2 getHost() {
        return this.targetHost;
    }

    @Override
    public InetAddress getLocalAddress() {
        return this.localAddress;
    }

    public InetSocketAddress getLocalSocketAddress() {
        if (this.localAddress == null) return null;
        InetSocketAddress inetSocketAddress = new InetSocketAddress(this.localAddress, 0);
        return inetSocketAddress;
    }

    @Override
    public int getPort() {
        if (this.layers == null) return 1;
        int n = this.layers.size() + 1;
        return n;
    }

    @Override
    public HostPort2 getHostByPort(int param1) {
        HostPort2 hostPort2;
        ArgumentAssertions.checkNonNegativeInt(param1, "Hop index");
        int v2 = this.getPort();
        ArgumentAssertions.checkState(param1 < v2, "Hop index exceeds tracked route length");
        if (param1 >= v2 - 1) {
            hostPort2 = this.targetHost;
            return hostPort2;
        }
        hostPort2 = this.layers.get(param1);
        return hostPort2;
    }

    @Override
    public HostPort2 getLocalHost() {
        return this.layers != null && !this.layers.isEmpty() ? this.layers.get(0) : null;
    }

    @Override
    public boolean isSecure() {
        return this.tunnelledState == ConnectionEndpoint.AddressType.TUNNELLED;
    }

    @Override
    public boolean isTunnelled() {
        return this.layeredState == ConnectionEndpoint.ConnectionKind.LAYERED;
    }

    @Override
    public boolean isUnixDomain() {
        return this.secure;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof HttpRouteImpl)) return false;
        HttpRouteImpl v2 = (HttpRouteImpl)param1;
        if (this.secure != v2.secure) return false;
        if (this.tunnelledState != v2.tunnelledState) return false;
        if (this.layeredState != v2.layeredState) return false;
        if (!HashCodeHelper.equals(this.targetHost, v2.targetHost)) return false;
        if (!HashCodeHelper.equals(this.localAddress, v2.localAddress)) return false;
        if (!HashCodeHelper.equals(this.layers, v2.layers)) return false;
        return true;
    }

    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.targetHost);
        v1 = HashCodeHelper.hashObject(v1, this.localAddress);
        if (this.layers != null) {
            for (HostPort2 v3 : this.layers) {
                v1 = HashCodeHelper.hashObject(v1, v3);
            }
        }
        v1 = HashCodeHelper.hashBoolean(v1, this.secure);
        v1 = HashCodeHelper.hashObject(v1, (Object)this.tunnelledState);
        v1 = HashCodeHelper.hashObject(v1, (Object)this.layeredState);
        return v1;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder(50 + this.getPort() * 30);
        if (this.localAddress != null) {
            v1.append(this.localAddress);
            v1.append("->");
        }
        v1.append('{');
        if (this.tunnelledState == ConnectionEndpoint.AddressType.TUNNELLED) {
            v1.append('t');
        }
        if (this.layeredState == ConnectionEndpoint.ConnectionKind.LAYERED) {
            v1.append('l');
        }
        if (this.secure) {
            v1.append('s');
        }
        v1.append("}->");
        if (this.layers != null) {
            for (HostPort2 v3 : this.layers) {
                v1.append(v3);
                v1.append("->");
            }
        }
        v1.append(this.targetHost);
        return v1.toString();
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

