package com.preemptive.dasho.engine.rename;

public abstract class RenameRule {
    public final String name;
    public final String newName;

    public RenameRule(String param1, String param2) {
        if (param1 != null && param1.length() != 0) {
            this.name = param1;
            if (param2 != null && param2.length() == 0) {
                throw new IllegalArgumentException("newName cannot be blank");
            }
            this.newName = param2;
            return;
        }
        throw new IllegalArgumentException("name cannot be null/blank");
    }

    public final String getName() {
        return this.name;
    }

    public final String getNewName() {
        return this.newName;
    }
}
