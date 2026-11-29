package com.preemptive.dasho.engine.protection;

public enum TamperResponse {
    NONE("None"),
    EXIT("Exit"),
    HANG("Hang"),
    ERROR("Error"),
    EXCEPTION("Exception");

    private final String label;

    private TamperResponse(String param3) {
        this.label = param3;
    }

    public String toString() {
        return this.label;
    }

    public String getOptionName() {
        return this.name().toLowerCase();
    }

    public static TamperResponse fromOptionName(String param0) {
        TamperResponse v1 = NONE;
        if (param0 == null) return v1;
        if (param0.length() <= 0) return v1;
        try {
            return TamperResponse.valueOf(param0.trim().toUpperCase());
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return null;
        }
    }
}
