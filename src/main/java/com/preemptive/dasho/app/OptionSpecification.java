package com.preemptive.dasho.app;

public class OptionSpecification {
    public final String name;
    public final int parameterCount;
    public final String defaultValue;
    public String alias;
    public boolean enabled = true;
    public boolean caseInsensitive = true;
    private String cachedSummary;
    private String cachedParameters;

    public OptionSpecification(String param1) {
        this(param1, 0, null);
    }

    public OptionSpecification(String param1, String param2) {
        this(param1, 0, param2);
    }

    public OptionSpecification(String param1, int param2, String param3) {
        this.name = param1;
        this.parameterCount = param2;
        this.defaultValue = param3;
    }

    public final boolean equals(Object param1) {
        if (!(param1 instanceof OptionSpecification)) return false;
        if (!((OptionSpecification)param1).name.equals(this.name)) return false;
        return true;
    }

    public final int hashCode() {
        return this.name.hashCode();
    }

    public final String toString() {
        if (this.cachedSummary == null) {
            this.cachedSummary = this.name;
            if (this.parameterCount > 0) {
                this.cachedSummary = this.cachedSummary + " " + this.getParameterSummary();
            }
        }
        return this.cachedSummary;
    }

    public final String getParameterSummary() {
        if (this.cachedParameters == null) {
            StringBuilder v1 = new StringBuilder();
            int v2 = 0;
            while (true) {
                if (v2 >= this.parameterCount) {
                    this.cachedParameters = v1.toString();
                    break;
                }
                v1.append("<").append(this.getValueLabel(v2)).append('>');
                ++v2;
            }
        }
        return this.cachedParameters;
    }

    public String getValueLabel(int param1) {
        return "value" + Integer.toString(param1 + 1);
    }

    public boolean handleOption() {
        return true;
    }

    public boolean applyValue(int param1, String param2) {
        return true;
    }

    public boolean matches(String param1) {
        if (this.caseInsensitive) {
            if (param1.equalsIgnoreCase(this.name)) return true;
            if (this.alias == null) return false;
            if (!param1.equalsIgnoreCase(this.alias)) return false;
            return true;
        }
        if (param1.equals(this.name)) return true;
        if (this.alias == null) return false;
        if (!param1.equals(this.alias)) return false;
        return true;
    }
}
