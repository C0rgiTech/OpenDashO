package com.preemptive.dasho.project.rules;

import java.util.Properties;

public class PropertyLookup {
    private final Properties properties;

    public PropertyLookup(Properties param1) {
        this.properties = param1;
    }

    public String getProperty(String param1, String param2) {
        String v3 = this.properties.getProperty(param1);
        if (v3 == null) {
            return param2;
        }
        return v3;
    }
}
