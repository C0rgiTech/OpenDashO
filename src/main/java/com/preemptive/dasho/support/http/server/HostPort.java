package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.text.StringCache;
import org.eclipse.jetty.util.annotation.ManagedAttribute;

public class HostPort {
    private final String host;
    private final int port;

    public HostPort(String param1) throws IllegalArgumentException {
        if (param1 == null) {
            throw new IllegalArgumentException("No Authority");
        }
        try {
            if (param1.isEmpty()) {
                this.host = param1;
                this.port = 0;
                return;
            }
            if (param1.charAt(0) == '[') {
                int v332 = param1.lastIndexOf(93);
                if (v332 < 0) {
                    throw new IllegalArgumentException("Bad IPv6 host");
                }
                this.host = param1.substring(0, v332 + 1);
                if (param1.length() <= v332 + 1) {
                    this.port = 0;
                    return;
                }
                if (param1.charAt(v332 + 1) != ':') {
                    throw new IllegalArgumentException("Bad IPv6 port");
                }
                this.port = HostPort.parsePort(param1.substring(v332 + 2));
                return;
            }
            int v332 = param1.lastIndexOf(58);
            if (v332 < 0) {
                this.host = param1;
                this.port = 0;
                return;
            }
            if (v332 == param1.indexOf(58)) {
                this.host = param1.substring(0, v332);
                this.port = HostPort.parsePort(param1.substring(v332 + 1));
                return;
            }
            this.host = "[" + param1 + "]";
            this.port = 0;
            return;
        }
        catch (IllegalArgumentException v332) {
            throw v332;
        }
        catch (Exception v332) {
            throw new IllegalArgumentException("Bad HostPort", v332);
        }
    }

    @ManagedAttribute(value="host")
    public String getHost() {
        return this.host;
    }

    @ManagedAttribute(value="port")
    public int getPort() {
        return this.port;
    }

    public boolean hasHost() {
        return StringCache.isDigits(this.host);
    }

    public boolean hasPort() {
        if (this.port <= 0) return false;
        return true;
    }

    public String toString() {
        if (this.port > 0) {
            return this.host + ":" + this.port;
        }
        return this.host;
    }

    public static String normalizeHost(String param0) {
        if (param0 != null && !param0.isEmpty() && param0.charAt(0) != '[' && param0.indexOf(58) >= 0) {
            return "[" + param0 + "]";
        }
        return param0;
    }

    public static int parsePort(String param0) throws IllegalArgumentException {
        if (StringCache.isBlank(param0)) {
            throw new IllegalArgumentException("Bad port");
        }
        int v1 = Integer.parseInt(param0);
        if (v1 > 0 && v1 <= 65535) {
            return v1;
        }
        throw new IllegalArgumentException("Bad port");
    }
}
