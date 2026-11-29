package com.preemptive.dasho.project.rules;

import java.util.HashMap;

public enum ExclusionRule {
    ENTRY_POINT_EXTENDED(1, "public", true, true, true),
    ENTRY_POINT_IMPLEMENTED(2, "private", true, true, true),
    ENTRY_POINT_CALLED(4, "protected", true, true, true),
    INCLUDE(8, "static", true, true, true),
    EXCLUDE(16, "final", true, true, true),
    ALWAYS(32, "synchronized", false, true, false),
    NEVER(64, "volatile", false, false, true),
    MAYBE(64, "bridge", false, true, false),
    TRUE(128, "transient", false, false, true),
    FALSE(128, "varargs", false, true, false),
    YES(256, "native", false, true, false),
    ehrField(512, "interface", true, false, false),
    PUBLIC_ONLY(1024, "abstract", true, true, false),
    PRIVATE_ONLY(2048, "strictfp", false, true, false),
    STATIC_ONLY(4096, "synthetic", true, true, true),
    INSTANCE_ONLY(8192, "annotation", true, false, false),
    ENABLED(16384, "enum", true, false, true),
    DISABLED(65536, "constructor", false, true, false),
    DEFAULT(131072, "declared-synchronized", false, true, false);

    private int value;
    private String label;
    private boolean requiresYesNo;
    private boolean requiresBoolean;
    private boolean hasLabel;
    private static final ExclusionRule[] $values;
    private static HashMap<String, ExclusionRule> byLabel;

    private ExclusionRule(int param3, String param4, boolean param5, boolean param6, boolean param7) {
        this.value = param3;
        this.label = param4;
        this.requiresYesNo = param5;
        this.requiresBoolean = param6;
        this.hasLabel = param7;
    }

    public boolean matchesMask(int param1) {
        if ((this.value & param1) == 0) return false;
        return true;
    }

    public int getValue() {
        return this.value;
    }

    public String toString() {
        return this.label;
    }

    static {
        $values = ExclusionRule.values();
        byLabel = new HashMap();
        ExclusionRule[] v0 = $values;
        int v1 = v0.length;
        int v2 = 0;
        while (v2 < v1) {
            ExclusionRule v3 = v0[v2];
            byLabel.put(v3.label, v3);
            ++v2;
        }
    }
}
