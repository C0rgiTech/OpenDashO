package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.SchemePortResolver;
import com.preemptive.dasho.UnsupportedSchemeException;

public class DefaultPortResolver
implements SchemePortResolver {
    public static final DefaultPortResolver INSTANCE = new DefaultPortResolver();

    @Override
    public int getPort(HostPort2 param1) throws UnsupportedSchemeException {
        ArgumentAssertions.checkNotNull(param1, "HTTP host");
        int v2 = param1.getPort();
        if (v2 > 0) {
            return v2;
        }
        String v3 = param1.getScheme();
        if (v3.equalsIgnoreCase("http")) {
            return 80;
        }
        if (!v3.equalsIgnoreCase("https")) {
            throw new UnsupportedSchemeException(v3 + " protocol is not supported");
        }
        return 443;
    }
}

