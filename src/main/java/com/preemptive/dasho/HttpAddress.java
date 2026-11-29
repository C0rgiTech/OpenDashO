package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ConnectionEndpoint;
import com.preemptive.dasho.HashCodeHelper;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.Preconditions3;
import java.net.InetAddress;

public final class HttpAddress
implements ConnectionEndpoint,
Cloneable {
    private final HostPort2 hostName;
    private final InetAddress address;
    private boolean port;
    private HostPort2[] localAddress;
    private ConnectionEndpoint.AddressType remoteAddress;
    private ConnectionEndpoint.ConnectionKind resolvedHost;
    private boolean secure;

    public HttpAddress(HostPort2 param1, InetAddress param2) {
        ArgumentAssertions.checkNotNull(param1, "Target host");
        this.hostName = param1;
        this.address = param2;
        this.remoteAddress = ConnectionEndpoint.AddressType.PLAIN;
        this.resolvedHost = ConnectionEndpoint.ConnectionKind.PLAIN;
    }

    public HttpAddress(HttpRouteImpl param1) {
        this(param1.getHost(), param1.getLocalAddress());
    }

    public void setSecure(boolean param1) {
        Preconditions3.checkState(!this.port, "Already connected");
        this.port = true;
        this.secure = param1;
    }

    public void setHost(HostPort2 param1, boolean param2) {
        ArgumentAssertions.checkNotNull(param1, "Proxy host");
        Preconditions3.checkState(!this.port, "Already connected");
        this.port = true;
        this.localAddress = new HostPort2[]{param1};
        this.secure = param2;
    }

    public void setLocal(boolean param1) {
        Preconditions3.checkState(this.port, "No tunnel unless connected");
        Preconditions3.checkNotNull(this.localAddress, "No tunnel without proxy");
        this.remoteAddress = ConnectionEndpoint.AddressType.TUNNELLED;
        this.secure = param1;
    }

    public void setForeign(HostPort2 param1, boolean param2) {
        ArgumentAssertions.checkNotNull(param1, "Proxy host");
        Preconditions3.checkState(this.port, "No tunnel unless connected");
        Preconditions3.checkNotNull(this.localAddress, "No tunnel without proxy");
        HostPort2[] v3 = new HostPort2[this.localAddress.length + 1];
        System.arraycopy(this.localAddress, 0, v3, 0, this.localAddress.length);
        v3[v3.length - 1] = param1;
        this.localAddress = v3;
        this.secure = param2;
    }

    public void setResolved(boolean param1) {
        Preconditions3.checkState(this.port, "No layered protocol unless connected");
        this.resolvedHost = ConnectionEndpoint.ConnectionKind.LAYERED;
        this.secure = param1;
    }

    @Override
    public HostPort2 getHost() {
        return this.hostName;
    }

    @Override
    public InetAddress getLocalAddress() {
        return this.address;
    }

    @Override
    public int getPort() {
        int v1 = 0;
        if (this.port) {
            v1 = this.localAddress == null ? 1 : this.localAddress.length + 1;
        }
        return v1;
    }

    @Override
    public HostPort2 getHostByPort(int param1) {
        ArgumentAssertions.checkNonNegativeInt(param1, "Hop index");
        int v2 = this.getPort();
        ArgumentAssertions.checkState(param1 < v2, "Hop index exceeds tracked route length");
        if (param1 >= v2 - 1) return this.hostName;
        return this.localAddress[param1];
    }

    @Override
    public HostPort2 getLocalHost() {
        if (this.localAddress == null) {
            return null;
        }
        HostPort2 hostPort2 = this.localAddress[0];
        return hostPort2;
    }

    @Override
    public boolean isSecure() {
        if (this.remoteAddress != ConnectionEndpoint.AddressType.TUNNELLED) return false;
        return true;
    }

    @Override
    public boolean isTunnelled() {
        return this.resolvedHost == ConnectionEndpoint.ConnectionKind.LAYERED;
    }

    @Override
    public boolean isUnixDomain() {
        return this.secure;
    }

    public HttpRouteImpl getProtocol() {
        return !this.port ? null : new HttpRouteImpl(this.hostName, this.address, this.localAddress, this.secure, this.remoteAddress, this.resolvedHost);
    }

    public boolean equals(Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof HttpAddress)) {
            return false;
        }
        HttpAddress v2 = (HttpAddress)param1;
        if (this.port != v2.port) return false;
        if (this.secure != v2.secure) return false;
        if (this.remoteAddress != v2.remoteAddress) return false;
        if (this.resolvedHost != v2.resolvedHost) return false;
        if (!HashCodeHelper.equals(this.hostName, v2.hostName)) return false;
        if (!HashCodeHelper.equals(this.address, v2.address)) return false;
        if (!HashCodeHelper.arrayEquals(this.localAddress, v2.localAddress)) return false;
        return true;
    }

    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.hostName);
        v1 = HashCodeHelper.hashObject(v1, this.address);
        if (this.localAddress != null) {
            for (HostPort2 v5 : this.localAddress) {
                v1 = HashCodeHelper.hashObject(v1, v5);
            }
        }
        v1 = HashCodeHelper.hashBoolean(v1, this.port);
        v1 = HashCodeHelper.hashBoolean(v1, this.secure);
        v1 = HashCodeHelper.hashObject(v1, (Object)this.remoteAddress);
        v1 = HashCodeHelper.hashObject(v1, (Object)this.resolvedHost);
        return v1;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder(50 + this.getPort() * 30);
        v1.append("RouteTracker[");
        if (this.address != null) {
            v1.append(this.address);
            v1.append("->");
        }
        v1.append('{');
        if (this.port) {
            v1.append('c');
        }
        if (this.remoteAddress == ConnectionEndpoint.AddressType.TUNNELLED) {
            v1.append('t');
        }
        if (this.resolvedHost == ConnectionEndpoint.ConnectionKind.LAYERED) {
            v1.append('l');
        }
        if (this.secure) {
            v1.append('s');
        }
        v1.append("}->");
        if (this.localAddress != null) {
            for (HostPort2 v5 : this.localAddress) {
                v1.append(v5);
                v1.append("->");
            }
        }
        v1.append(this.hostName);
        v1.append(']');
        return v1.toString();
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

