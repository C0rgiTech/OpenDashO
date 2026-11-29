package com.preemptive.dasho;

import com.preemptive.dasho.JdkHomeLayout;

public class JavaInstallationFactory {
    public JdkHomeLayout createInstallation(String param1) {
        return new JdkHomeLayout(param1);
    }
}

