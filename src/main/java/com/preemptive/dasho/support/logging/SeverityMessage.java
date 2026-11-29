package com.preemptive.dasho.support.logging;

public abstract class SeverityMessage
implements Comparable<SeverityMessage> {
    private final int severity;
    private final String message;

    public static String formatMessage(int param0, String param1) {
        return param0 == 2 ? param1 : SeverityMessage.severityName(param0) + ": " + param1;
    }

    public SeverityMessage(int param1, String param2) {
        if (param1 < 0) throw new IllegalArgumentException("type");
        if (param1 > 2) {
            throw new IllegalArgumentException("type");
        }
        if (param2 == null) throw new IllegalArgumentException("message");
        if (param2.length() != 0) {
            this.severity = param1;
            this.message = param2;
            return;
        }
        throw new IllegalArgumentException("message");
    }

    public boolean equals(Object param1) {
        if (param1 == this) return true;
        if (!(param1 instanceof SeverityMessage)) return false;
        if (this.compareTo((SeverityMessage)param1) != 0) return false;
        return true;
    }

    public int hashCode() {
        return this.message.hashCode() + this.severity;
    }

    public String toString() {
        return SeverityMessage.formatMessage(this.severity, this.message);
    }

    public final int getSeverity() {
        return this.severity;
    }

    public String getMessage() {
        return this.message;
    }

    @Override
    public int compareTo(SeverityMessage param1) {
        int v2 = this.severity - param1.severity;
        if (v2 == 0) {
            v2 = this.getMessage().compareTo(param1.getMessage());
        }
        return v2;
    }

    public static String severityName(int param0) {
        switch (param0) {
            default: {
                return Integer.toString(param0);
            }
            case 0: {
                return "Error";
            }
            case 1: {
                return "Warning";
            }
            case 2:
        }
        return "Note";
    }
}
