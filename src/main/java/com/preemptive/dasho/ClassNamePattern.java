package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.RuleKind;

public class ClassNamePattern {
    private String patternText = null;
    private boolean wildcard = false;
    private RuleKind memberReference = null;
    private boolean negated = true;
    private String description = "";

    public void reset() {
        this.patternText = "**";
    }

    public void resolveMembers(ClassName param1) {
        this.patternText = param1.getDottedName();
    }

    public void clear() {
        this.wildcard = true;
    }

    public void setMemberReference(RuleKind param1) {
        this.memberReference = param1;
    }

    public void setNegated(boolean param1) {
        this.negated = param1;
    }

    public boolean isWildcard() {
        return this.negated;
    }

    public RuleKind getMemberReference() {
        return this.memberReference;
    }

    public void setPatternText(String param1) {
        this.description = param1;
    }

    public String getDescription() {
        return this.description;
    }

    public boolean isNegated() {
        return this.wildcard;
    }

    public String getPatternText() {
        return this.patternText;
    }
}

