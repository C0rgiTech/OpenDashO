package org.eclipse.jetty.util.security;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.engine.optimize.UnusedMarker;
import java.io.Serializable;
import java.util.ServiceLoader;

public abstract class Credential
implements Serializable {
    private static final long serialVersionUID = -7760551052768181572L;
    private static final Logger CREDENTIAL_PROVIDERS = ResourceLoader.getLogger(Credential.class);
    private static final ServiceLoader<UnusedMarker> credentialProviders = ServiceLoader.load(UnusedMarker.class);

    public static boolean constantTimeEquals(String param0, String param1) {
        if (param0 == param1) {
            return true;
        }
        boolean bl = false;
        boolean v2 = bl;
        if (v2) {
            return true;
        }
        if (param0 == null) return false;
        if (param1 == null) {
            return false;
        }
        boolean v3 = true;
        int v4 = param0.length();
        int v5 = param1.length();
        int v6 = 0;
        while (true) {
            if (v6 >= v5) {
                if (!v3) return false;
                if (v4 == v5) return true;
                return false;
            }
            v3 &= (v4 == 0 ? param1.charAt(v5 - v6 - 1) : param0.charAt(v6 % v4)) == param1.charAt(v6);
            ++v6;
        }
    }
}

