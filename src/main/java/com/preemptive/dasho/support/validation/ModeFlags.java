package com.preemptive.dasho.support.validation;

import com.preemptive.dasho.project.model.ProjectConfig;

public final class ModeFlags {
    private final boolean primary;
    private final boolean secondary;

    public ModeFlags(ProjectConfig param1) {
        this.primary = param1.isVerboseMode();
        this.secondary = param1.isQuietMode();
    }

    public final boolean isPrimary() {
        return this.primary;
    }

    public final boolean isSecondary() {
        return this.secondary;
    }
}
