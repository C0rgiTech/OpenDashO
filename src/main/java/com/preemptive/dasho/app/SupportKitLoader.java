package com.preemptive.dasho.app;

import com.preemptive.dasho.app.analytics.RuntimeContext;
import com.preemptive.dasho.gui.controls.RuntimeIntelligence;

public final class SupportKitLoader {
    private static RuntimeContext supportKit;

    public static synchronized RuntimeContext getSupportKit() {
        if (supportKit != null) return supportKit;
        try {
            supportKit = new RuntimeIntelligence("7.7.1.20+23fbfce");
            if (supportKit != null) return supportKit;
        }
        catch (Exception v0) {
            throw new RuntimeException(v0);
        }
        throw new RuntimeException("Unable to load PA SupportKit: java15");
    }
}
