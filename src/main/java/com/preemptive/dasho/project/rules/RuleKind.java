package com.preemptive.dasho.project.rules;

public enum RuleKind {
    CONSTRUCTOR_RULE(true),
    METHOD_RULE(true),
    CLASS_RULE(true),
    FIELD_RULE(true),
    APPLET_RULE(false),
    NAME_RULE(true),
    STATIC_METHOD_RULE(false),
    PACKAGE_RULE(false),
    EJB_RULE(false),
    ACCESSOR_RULE(true),
    ENTRY_POINT_RULE(false),
    MAIN_CLASS_RULE(false),
    MIDLET_RULE(false),
    CLASS_MEMBER_RULE(false),
    ANNOTATION_RULE(true),
    INJECTION_RULE(true),
    SERVICE_RULE(true),
    SERVLET_RULE(false);

    private final boolean selectable;

    private RuleKind(boolean param3) {
        this.selectable = param3;
    }

    public boolean isSelectable() {
        return this.selectable;
    }
}
