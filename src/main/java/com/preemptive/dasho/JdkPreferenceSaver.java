package com.preemptive.dasho;

import com.preemptive.dasho.JdkHomeLayout;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.UserPreferences;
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

