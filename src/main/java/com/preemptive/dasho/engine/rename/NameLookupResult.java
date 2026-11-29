package com.preemptive.dasho.engine.rename;

import java.util.Objects;

public class NameLookupResult {
    private final boolean found;
    private final String name;
    public static final NameLookupResult FOUND = new NameLookupResult(true, null);

    private NameLookupResult(boolean param1, String param2) {
        this.found = param1;
        this.name = param2;
    }

    public static NameLookupResult missing(String param0) {
        return new NameLookupResult(false, param0);
    }

    public String getName() {
        return this.name;
    }

    public boolean isFound() {
        return this.found;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null || this.getClass() != param1.getClass()) {
            return false;
        }
        NameLookupResult v2 = (NameLookupResult)param1;
        return this.found == v2.found && Objects.equals(this.name, v2.name);
    }

    public int hashCode() {
        return Objects.hash(this.found, this.name);
    }
}
