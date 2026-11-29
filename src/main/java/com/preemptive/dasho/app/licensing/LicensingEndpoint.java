package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;

public class LicensingEndpoint {
    private final Platform client;
    private static LicensingEndpoint INSTANCE = null;

    public static LicensingEndpoint getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new LicensingEndpoint(PlatformUtils.getInstance());
        }
        return INSTANCE;
    }

    public LicensingEndpoint(Platform param1) {
        this.client = param1;
    }

    public String getHostName() {
        String v1 = this.client.getLibraryName("DASHO_LICENSING_HOST");
        if (v1 == null) {
            return "licensing.preemptive.com";
        }
        String string = v1;
        return string;
    }

    public String buildUrl(LicensingService param1) {
        return String.format("https://%s/ars2%s", this.getHostName(), param1.secureTemplate);
    }

    public static enum LicensingService {
        ENUM_VALUES("/check-license", true),
        hostName("/activate-license", true),
        pathPrefix("/check-version", false);

        public final String secureTemplate;
        public final boolean checkPath;

        private LicensingService(String param3, boolean param4) {
            this.secureTemplate = param3;
            this.checkPath = param4;
        }
    }
}
