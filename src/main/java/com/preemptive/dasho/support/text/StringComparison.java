package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.io.PathUtilities;
import java.util.Objects;

public enum StringComparison {
    Sensitive("Sensitive", true),
    Insensitive("Insensitive", false),
    System("System", !PathUtilities.isWindows());

    private static final long serialVersionUID = -6343169151696340687L;
    private final String label;
    private final transient boolean sensitive;

    private StringComparison(String param3, boolean param4) {
        this.label = param3;
        this.sensitive = param4;
    }

    public boolean matches(String param1, String param2) {
        boolean bl;
        Objects.requireNonNull(param1, "str1");
        Objects.requireNonNull(param2, "str2");
        if (this.sensitive) {
            bl = param1.equals(param2);
            return bl;
        }
        bl = param1.equalsIgnoreCase(param2);
        return bl;
    }

    public String toString() {
        return this.label;
    }
}
