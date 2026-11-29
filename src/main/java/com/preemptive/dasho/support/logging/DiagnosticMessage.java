package com.preemptive.dasho.support.logging;

public class DiagnosticMessage {
    private final String key;
    private final String message;
    private final String detail;
    private final boolean isError;

    public DiagnosticMessage(String param1, String param2, boolean param3) {
        this.key = param1;
        this.message = param2;
        this.isError = param3;
        this.detail = null;
    }

    public DiagnosticMessage(String param1, String param2, String param3) {
        this.key = param1;
        this.message = param2;
        this.isError = false;
        this.detail = param3;
    }

    public String getKey() {
        return this.key;
    }

    public boolean isError() {
        return this.isError;
    }

    public String getDetail() {
        return this.detail;
    }

    public String getMessage() {
        return this.message;
    }
}
