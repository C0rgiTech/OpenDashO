package com.preemptive.dasho.project.rules;

public enum MatchPlacement {
    BEGINNING("Beginning"),
    END("End"),
    BEGINNING_AND_END("BeginningAndEnd", "Beginning and End");

    private final String name;
    private final String displayName;

    private MatchPlacement(String param3) {
        this(param3, param3);
    }

    private MatchPlacement(String param3, String param4) {
        this.name = param3;
        this.displayName = param4;
    }

    public String getName() {
        return this.name;
    }

    public String toString() {
        return this.displayName;
    }

    public static MatchPlacement fromString(String param0) {
        if (param0 == null) {
            throw new IllegalArgumentException(param0);
        }
        String v0 = param0.toLowerCase();
        for (MatchPlacement v4 : MatchPlacement.values()) {
            if (v4.name.toLowerCase().equals(v0)) {
                return v4;
            }
        }
        throw new IllegalArgumentException(param0);
    }
}
