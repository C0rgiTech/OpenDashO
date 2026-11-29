package com.preemptive.dasho;

import com.preemptive.dasho.HostResolver;
import com.preemptive.dasho.LicensingEndpoint;
import com.preemptive.dasho.NonNull;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;

public class ServerIdentifier {
    private final HostResolver configuration;
    private final LicensingEndpoint hostResolver;
    private String cachedIdentifier = null;
    private String cachedHost = null;

    public ServerIdentifier(HostResolver param1, LicensingEndpoint param2) {
        this.configuration = param1;
        this.hostResolver = param2;
    }

    @NonNull
    public String getServerIdentifier() {
        if (this.cachedIdentifier != null) {
            return this.cachedIdentifier;
        }
        String v1 = this.getConfiguredIdentifier();
        if (v1 != null) {
            this.cachedIdentifier = this.normalizeIdentifier(v1);
            return this.cachedIdentifier;
        }
        ServerIdentifier serverIdentifier = this;
        this.cachedIdentifier = serverIdentifier.normalizeIdentifier(serverIdentifier.getHost());
        if (this.cachedIdentifier == null) return "000000000000";
        String string = this.cachedIdentifier;
        return string;
    }

    @Nullable
    private final String getConfiguredIdentifier() {
        return this.configuration.getMachineId();
    }

    @Nullable
    public String getHost() {
        if (this.cachedHost != null) {
            return this.cachedHost;
        }
        this.cachedHost = this.configuration.formatHostPort(this.hostResolver.getHostName(), 443);
        return this.cachedHost;
    }

    @NonNull
    public List<String> getAddresses(String param1) {
        return this.configuration.resolveAddresses(param1);
    }

    private final String normalizeIdentifier(String param1) {
        if (param1 == null) {
            return null;
        }
        param1 = param1.replaceAll("[-{}]", "");
        return param1.toUpperCase(Locale.ROOT);
    }
}

