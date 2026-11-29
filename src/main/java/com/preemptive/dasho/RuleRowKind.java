package com.preemptive.dasho;

import com.preemptive.dasho.ExcludeMode;

public enum RuleRowKind {
    LABEL("Label", 10, ExcludeMode.GLOBAL_EXCLUDE),
    CLASS_TYPE("ClassType", 20, ExcludeMode.DEFAULT),
    TYPE("Type", 30, ExcludeMode.GLOBAL_EXCLUDE),
    MATCH_RULE_GROUP("MatchRuleGroup", 40, ExcludeMode.BOTH),
    NAME("Name", 50, ExcludeMode.BOTH),
    SIGNATURE("Signature", 60, ExcludeMode.SPRING_BEAN),
    ANNOTATIONS("Annotations", 70, ExcludeMode.GLOBAL_EXCLUDE),
    SUPERTYPE("Supertype", 80, ExcludeMode.DEFAULT),
    MODIFIERS("Modifiers", 90, ExcludeMode.DEFAULT),
    SELECT_CLASS("SelectClass", 95, ExcludeMode.DEFAULT),
    RENAME("Rename", 100, ExcludeMode.DEFAULT),
    SPECIAL_TEXT_FIELD("SpecialTextField", 110, ExcludeMode.SPRING_BEAN_ONLY),
    RENAME_CLASS("RenameClass", 120, ExcludeMode.NONE),
    SPECIAL_CHECK_BOX("SpecialCheckBox", 130, ExcludeMode.SPRING_BEAN_ONLY),
    SPECIAL_CHECK_BOX_2("SpecialCheckBox2", 140, ExcludeMode.SPRING_BEAN_ONLY),
    RENAME_MEMBERS("RenameMembers", 150, ExcludeMode.NONE),
    SELECT("Select", 160, ExcludeMode.DEFAULT),
    UPDATE_REFERENCES("UpdateReferences", 170, ExcludeMode.GLOBAL_EXCLUDE_ONLY);

    private final int priority;
    private ExcludeMode fieldType;
    private final String label;

    private RuleRowKind(String param3, int param4, ExcludeMode param5) {
        this.priority = param4;
        this.fieldType = param5;
        this.label = param3;
    }

    public int getPriority() {
        return this.priority;
    }

    public boolean isShown() {
        return this.fieldType.isSecondEnabled();
    }

    public boolean isBooleanField() {
        return this.fieldType.isFirstEnabled();
    }

    public String getKey() {
        return this.toString().toLowerCase();
    }

    public boolean isTextInput() {
        return this.fieldType.isSpringBeanOnly();
    }

    public String toString() {
        return this.label;
    }

    public String getLabel() {
        return this.label;
    }
}

