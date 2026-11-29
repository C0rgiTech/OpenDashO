package com.preemptive.dasho.app;

import com.preemptive.dasho.support.io.JdkHomeLayout;

public class JavaInstallationFactory {
    public JdkHomeLayout createInstallation(String param1) {
        return new JdkHomeLayout(param1);
    }
}
