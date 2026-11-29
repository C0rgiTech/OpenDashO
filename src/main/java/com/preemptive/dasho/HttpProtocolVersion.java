package com.preemptive.dasho;

import com.preemptive.dasho.ProtocolVersion;

public final class HttpProtocolVersion
extends ProtocolVersion {
    private static final long serialVersionUID = -5856653513894415344L;
    public static final HttpProtocolVersion HTTP_0_9 = new HttpProtocolVersion(0, 9);
    public static final HttpProtocolVersion HTTP_1_0 = new HttpProtocolVersion(1, 0);
    public static final HttpProtocolVersion HTTP_1_1 = new HttpProtocolVersion(1, 1);

    public HttpProtocolVersion(int param1, int param2) {
        super("HTTP", param1, param2);
    }

    @Override
    public ProtocolVersion createVersion(int param1, int param2) {
        if (param1 == this.majorVersion && param2 == this.minorVersion) {
            return this;
        }
        if (param1 == 1) {
            if (param2 == 0) {
                return HTTP_1_0;
            }
            if (param2 == 1) {
                return HTTP_1_1;
            }
        }
        if (param1 == 0 && param2 == 9) {
            return HTTP_0_9;
        }
        return new HttpProtocolVersion(param1, param2);
    }
}

