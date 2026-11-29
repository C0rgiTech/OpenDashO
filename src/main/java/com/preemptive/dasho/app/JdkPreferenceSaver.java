package com.preemptive.dasho.app;

import com.preemptive.dasho.support.io.JdkHomeLayout;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.exception.PropertyException;
import java.io.File;

public class JdkPreferenceSaver {
    public static void saveJdk(Project param0) {
        try {
            String v1 = param0.getSpringBootVersion();
            File v2 = new File(v1);
            if (!JdkHomeLayout.isValidHome(v2)) return;
            UserPreferences.storeAutoUpdatePath("last.jdk", v2);
            return;
        }
        catch (PropertyException propertyException) {
            return;
        }
    }
}
