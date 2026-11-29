package com.preemptive.dasho.project.rules;

public enum ExcludeMode {
    SPRING_BEAN_ONLY(Preset.SpringBeanOnly),
    NONE(false, false),
    GLOBAL_EXCLUDE_ONLY(Preset.GlobalExcludeOnly),
    BOTH(true, true),
    GLOBAL_EXCLUDE(false, true),
    SPRING_BEAN(true, false),
    DEFAULT(false, false);

    private final boolean firstEnabled;
    private final boolean secondEnabled;
    private final boolean springBeanOnly;
    private final boolean globalExcludeOnly;

    private ExcludeMode(Preset param3) {
        this.springBeanOnly = param3 == Preset.SpringBeanOnly;
        this.globalExcludeOnly = param3 == Preset.GlobalExcludeOnly;
        this.secondEnabled = false;
        this.firstEnabled = false;
    }

    private ExcludeMode(boolean param3, boolean param4) {
        this.firstEnabled = param3;
        this.secondEnabled = param4;
        this.springBeanOnly = false;
        this.globalExcludeOnly = false;
    }

    public boolean isFirstEnabled() {
        return this.firstEnabled;
    }

    public boolean isSecondEnabled() {
        return this.secondEnabled;
    }

    public boolean isSpringBeanOnly() {
        return this.springBeanOnly;
    }

    public static enum Preset {
        SpringBeanOnly,
        GlobalExcludeOnly;

    }
}
