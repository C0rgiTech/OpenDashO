package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.support.text.StringUtils;

public enum ShelfLifeTarget {
    JAVA("shelflife-java.jar"),
    ANDROID("shelflife-android.jar");

    private String jarName;

    private ShelfLifeTarget(String param3) {
        this.jarName = param3;
    }

    public static ShelfLifeTarget fromName(String param0) {
        ShelfLifeTarget v1 = JAVA;
        if (StringUtils.isNumeric(param0)) return v1;
        try {
            param0 = param0.trim().toUpperCase();
            if (param0.equals("JAVA14")) return v1;
            return ShelfLifeTarget.valueOf(param0);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return v1;
        }
    }

    public String getJarName() {
        return this.jarName;
    }

    public String toString() {
        return this.name().toLowerCase();
    }
}
