package com.preemptive.dasho.app;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public enum ToolType {
    ANDROID,
    DOX,
    DOX_DESKTOP(DOX),
    EDITOR,
    DOX_SERVER(DOX),
    JDK,
    DOX_STANDARD(DOX),
    LUCIDATOR,
    DOX_SERVER_ENTERPRISE(DOX_SERVER),
    DOX_MOBILE(DOX),
    DOX_EMBEDDED(DOX),
    DOX_CLOUD(DOX),
    SIGNING_JAVA,
    SIGNING_ANDROID,
    DOX_SERVER_PRO(DOX_SERVER),
    DOX_SERVER_BASIC(DOX_SERVER),
    WIZARD_SYSTEM_JAVA,
    WIZARD_SYSTEM_ANDROID,
    PROPERTY;

    private ToolType parent;
    private static Map<ToolType, Set<ToolType>> descendants;

    private ToolType() {
        this.parent = null;
    }

    private ToolType(ToolType param3) {
        this.parent = param3;
    }

    public ToolType getParent() {
        return this.parent;
    }

    public static Set<ToolType> getDescendants(ToolType param0) {
        return descendants.get((Object)param0);
    }

    private static void addChild(Map<ToolType, Set<ToolType>> param0, ToolType param1, ToolType param2) {
        if (param1 == null) {
            return;
        }
        Set<ToolType> v3 = param0.get((Object)param1);
        if (v3 == null) {
            v3 = new HashSet<ToolType>();
            param0.put(param1, v3);
        }
        v3.add(param2);
    }

    private static Set<ToolType> getChildren(Map<ToolType, Set<ToolType>> param0, ToolType param1) {
        Set<ToolType> v2 = param0.get((Object)param1);
        if (v2 != null) {
            return v2;
        }
        return new HashSet<ToolType>();
    }

    private static Set<ToolType> collectDescendants(Map<ToolType, Set<ToolType>> param0, ToolType param1) {
        HashSet<ToolType> v2 = new HashSet<ToolType>();
        Set<ToolType> v3 = ToolType.getChildren(param0, param1);
        for (ToolType v5 : v3) {
            v2.add(v5);
            v2.addAll(ToolType.collectDescendants(param0, v5));
        }
        return v2;
    }

    static {
        descendants = new HashMap<ToolType, Set<ToolType>>();
        HashMap<ToolType, Set<ToolType>> v0 = new HashMap<ToolType, Set<ToolType>>();
        for (ToolType v4 : ToolType.values()) {
            ToolType.addChild(v0, v4.getParent(), v4);
        }
        ToolType[] v1 = ToolType.values();
        int v2 = v1.length;
        int v3 = 0;
        while (v3 < v2) {
            ToolType v4;
            v4 = v1[v3];
            descendants.put(v4, Collections.unmodifiableSet(ToolType.collectDescendants(v0, v4)));
            ++v3;
        }
    }
}
