package com.preemptive.dasho.project.rules;

import java.beans.Introspector;

public class PropertyAccessorDescriptor {
    private int accessKind;
    private String propertyName;
    private String suffix;

    public PropertyAccessorDescriptor(int param1, String param2) {
        this.accessKind = param1;
        this.propertyName = param2;
        this.suffix = null;
    }

    public int getAccessKind() {
        return this.accessKind;
    }

    public String getPropertyName() {
        return this.propertyName;
    }

    public void setSuffix(String param1) {
        this.suffix = param1;
    }

    public String getMethodName() {
        StringBuffer v1 = new StringBuffer(this.accessKind == 0 ? "get" : (this.accessKind == 1 ? "set" : "is"));
        if (this.suffix != null) {
            v1.append(this.suffix);
            return v1.toString();
        }
        v1.append(this.propertyName);
        return v1.toString();
    }

    public static PropertyAccessorDescriptor parse(String param0) {
        int v1 = -1;
        int v2 = -1;
        if (param0 == null) return null;
        if (param0.startsWith("get")) {
            v2 = 0;
            v1 = 3;
        } else if (param0.startsWith("set")) {
            v2 = 1;
            v1 = 3;
        } else if (param0.startsWith("is")) {
            v2 = 3;
            v1 = 2;
        }
        if (v1 > 0 && param0.length() > v1) {
            String v3 = param0.substring(v1);
            v3 = Introspector.decapitalize(v3);
            return new PropertyAccessorDescriptor(v2, v3);
        }
        return null;
    }

    public static boolean matchesProperty(String param0, String param1) {
        PropertyAccessorDescriptor v2 = PropertyAccessorDescriptor.parse(param0);
        if (v2 != null) {
            return v2.getPropertyName().equals(param1);
        }
        return false;
    }
}
