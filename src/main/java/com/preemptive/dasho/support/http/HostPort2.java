package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.collections.HashCodeHelper;
import java.io.Serializable;
import java.net.InetAddress;
import java.util.Locale;

public final class HostPort2
implements Cloneable,
Serializable {
    private static final long serialVersionUID = -7529410654042457626L;
    public final String host;
    public final String lowerCaseHost;
    public final int port;
    public final String scheme;
    public final InetAddress address;

    public HostPort2(String param1, int param2, String param3) {
        this.host = ArgumentAssertions.checkNoBlankChars(param1, "Host name");
        this.lowerCaseHost = param1.toLowerCase(Locale.ROOT);
        this.scheme = param3 != null ? param3.toLowerCase(Locale.ROOT) : "http";
        this.port = param2;
        this.address = null;
    }

    public HostPort2(String param1, int param2) {
        this(param1, param2, null);
    }

    public HostPort2(InetAddress param1, int param2, String param3) {
        this(ArgumentAssertions.checkNotNull(param1, "Inet address"), param1.getHostName(), param2, param3);
    }

    public HostPort2(InetAddress param1, String param2, int param3, String param4) {
        this.address = ArgumentAssertions.checkNotNull(param1, "Inet address");
        this.host = ArgumentAssertions.checkNotNull(param2, "Hostname");
        this.lowerCaseHost = this.host.toLowerCase(Locale.ROOT);
        this.scheme = param4 != null ? param4.toLowerCase(Locale.ROOT) : "http";
        this.port = param3;
    }

    public String getHost() {
        return this.host;
    }

    public int getPort() {
        return this.port;
    }

    public String getScheme() {
        return this.scheme;
    }

    public InetAddress getAddress() {
        return this.address;
    }

    public String asString() {
        StringBuilder v1 = new StringBuilder();
        v1.append(this.scheme);
        v1.append("://");
        v1.append(this.host);
        if (this.port != -1) {
            v1.append(':');
            v1.append(Integer.toString(this.port));
        }
        return v1.toString();
    }

    public String asAuthority() {
        if (this.port != -1) {
            StringBuilder v1 = new StringBuilder(this.host.length() + 6);
            v1.append(this.host);
            v1.append(":");
            v1.append(Integer.toString(this.port));
            return v1.toString();
        }
        return this.host;
    }

    public String toString() {
        return this.asString();
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof HostPort2)) return false;
        HostPort2 v2 = (HostPort2)param1;
        if (!this.lowerCaseHost.equals(v2.lowerCaseHost)) return false;
        if (this.port != v2.port) return false;
        if (!this.scheme.equals(v2.scheme)) return false;
        if (this.address == null) {
            if (v2.address != null) return false;
            return true;
        } else if (!this.address.equals(v2.address)) return false;
        return true;
    }

    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.lowerCaseHost);
        v1 = HashCodeHelper.hash(v1, this.port);
        v1 = HashCodeHelper.hashObject(v1, this.scheme);
        if (this.address != null) {
            v1 = HashCodeHelper.hashObject(v1, this.address);
        }
        return v1;
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
