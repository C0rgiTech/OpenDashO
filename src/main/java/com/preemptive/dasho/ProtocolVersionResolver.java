package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.DeprecatedFactory;
import com.preemptive.dasho.HttpProtocolVersion;
import com.preemptive.dasho.PropertyStore;
import com.preemptive.dasho.ProtocolVersion;

@Deprecated
public final class ProtocolVersionResolver
implements DeprecatedFactory {
    public static ProtocolVersion getProtocolVersion(PropertyStore param0) {
        ArgumentAssertions.checkNotNull(param0, "HTTP parameters");
        var v1 = param0.getParameter("http.protocol.version");
        if (v1 == null) {
            return HttpProtocolVersion.HTTP_1_1;
        }
        return (ProtocolVersion)v1;
    }
}

