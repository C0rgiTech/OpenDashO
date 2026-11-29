package com.preemptive.dasho.project.model;

import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.dox.model.SupertypeClassesType;

public class SimpleSupertypeClassesType
extends SupertypeClassesType {
    private String className;
    private String modifiers;
    private final boolean simplifyNames;

    public SimpleSupertypeClassesType(String param1, String param2) {
        this(param1, param2, false);
    }

    public SimpleSupertypeClassesType(String param1, String param2, boolean param3) {
        this.simplifyNames = param3;
        this.setName(param1);
        this.setModifiers(param2);
    }

    public void setName(String param1) {
        if (this.simplifyNames) {
            param1 = HtmlTextUtils.emptyToNull(param1);
        }
        this.className = param1;
    }

    public void setModifiers(String param1) {
        if (this.simplifyNames) {
            param1 = HtmlTextUtils.emptyToNull(param1);
        }
        this.modifiers = param1;
    }

    public String getName() {
        return this.className;
    }

    public String getModifiers() {
        if (this.simplifyNames) {
            return this.modifiers;
        }
        return HtmlTextUtils.nullToEmpty(this.modifiers);
    }
}
