package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.collections.HashCodeHelper;
import com.preemptive.dasho.support.http.HostPort2;
import java.util.Locale;

public class AuthScope2 {
    public static final String realm = null;
    public static final String scheme = null;
    public static final String hostName = null;
    public static final AuthScope2 originScope = new AuthScope2(realm, -1, scheme, hostName);
    private final String schemeName;
    private final String origin;
    private final String description;
    private final int port;
    private final HostPort2 address;

    public AuthScope2(String param1, int param2, String param3, String param4) {
        this.description = param1 == null ? realm : param1.toLowerCase(Locale.ROOT);
        this.port = param2 < 0 ? -1 : param2;
        this.origin = param3 == null ? scheme : param3;
        this.schemeName = param4 == null ? hostName : param4.toUpperCase(Locale.ROOT);
        this.address = null;
    }

    public AuthScope2(HostPort2 param1, String param2, String param3) {
        ArgumentAssertions.checkNotNull(param1, "Host");
        this.description = param1.getHost().toLowerCase(Locale.ROOT);
        this.port = param1.getPort() < 0 ? -1 : param1.getPort();
        this.origin = param2 == null ? null : param2;
        this.schemeName = param3 == null ? null : param3.toUpperCase(Locale.ROOT);
        this.address = param1;
    }

    public AuthScope2(HostPort2 param1) {
        this(param1, null, null);
    }

    public AuthScope2(String param1, int param2) {
        this(param1, param2, null, null);
    }

    public HostPort2 getHost() {
        return this.address;
    }

    public String getScheme() {
        return this.description;
    }

    public int getPort() {
        return this.port;
    }

    public String getRealm() {
        return this.schemeName;
    }

    public int compareTo(AuthScope2 param1) {
        int v2 = 0;
        if (HashCodeHelper.equals(this.schemeName, param1.schemeName)) {
            v2 = 1;
        } else if (this.schemeName != null && param1.schemeName != null) {
            return -1;
        }
        if (HashCodeHelper.equals(this.origin, param1.origin)) {
            v2 += 2;
        } else if (this.origin != null && param1.origin != null) {
            return -1;
        }
        if (this.port == param1.port) {
            v2 += 4;
        } else if (this.port != -1 && param1.port != -1) {
            return -1;
        }
        if (HashCodeHelper.equals(this.description, param1.description)) {
            return v2 += 8;
        }
        if (this.description == null) return v2;
        if (param1.description == null) return v2;
        return -1;
    }

    public boolean equals(Object param1) {
        if (param1 == null) {
            return false;
        }
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof AuthScope2)) {
            return super.equals(param1);
        }
        AuthScope2 v2 = (AuthScope2)param1;
        if (!HashCodeHelper.equals(this.description, v2.description)) return false;
        if (this.port != v2.port) return false;
        if (!HashCodeHelper.equals(this.origin, v2.origin)) return false;
        if (HashCodeHelper.equals(this.schemeName, v2.schemeName)) return true;
        return false;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        if (this.schemeName != null) {
            v1.append(this.schemeName.toUpperCase(Locale.ROOT));
            v1.append(' ');
        }
        if (this.origin != null) {
            v1.append('\'');
            v1.append(this.origin);
            v1.append('\'');
        } else {
            v1.append("<any realm>");
        }
        if (this.description == null) return v1.toString();
        v1.append('@');
        v1.append(this.description);
        if (this.port < 0) return v1.toString();
        v1.append(':');
        v1.append(this.port);
        return v1.toString();
    }

    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.description);
        v1 = HashCodeHelper.hash(v1, this.port);
        v1 = HashCodeHelper.hashObject(v1, this.origin);
        v1 = HashCodeHelper.hashObject(v1, this.schemeName);
        return v1;
    }
}
