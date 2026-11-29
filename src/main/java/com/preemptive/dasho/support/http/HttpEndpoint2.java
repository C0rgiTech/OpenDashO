package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.text.TextPredicates;
import java.util.Locale;

public final class HttpEndpoint2 {
    private final String host;
    private final int port;
    private final String path;
    private final boolean secure;

    public HttpEndpoint2(String param1, int param2, String param3, boolean param4) {
        ArgumentAssertions.checkNotBlank(param1, "Host");
        ArgumentAssertions.checkNonNegativeInt(param2, "Port");
        ArgumentAssertions.checkNotNull(param3, "Path");
        this.host = param1.toLowerCase(Locale.ROOT);
        this.port = param2;
        this.path = !TextPredicates.isNumeric(param3) ? param3 : "/";
        this.secure = param4;
    }

    public String getHost() {
        return this.host;
    }

    public String getPath() {
        return this.path;
    }

    public int getPort() {
        return this.port;
    }

    public boolean isSecure() {
        return this.secure;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append('[');
        if (this.secure) {
            v1.append("(secure)");
        }
        v1.append(this.host);
        v1.append(':');
        v1.append(Integer.toString(this.port));
        v1.append(this.path);
        v1.append(']');
        return v1.toString();
    }
}
