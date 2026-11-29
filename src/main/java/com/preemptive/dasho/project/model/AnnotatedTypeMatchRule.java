package com.preemptive.dasho.project.model;

import com.preemptive.dasho.bytecode.model.AnnotationExpression;
import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.PatternMatchType;
import com.preemptive.dasho.project.rules.PatternMatcher2;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;

public class AnnotatedTypeMatchRule
implements AnnotationExpression {
    private Boolean cachedFlag = null;
    private final AnnotatedJavaType javaType;

    public AnnotatedTypeMatchRule(AnnotatedJavaType param1) {
        this.javaType = param1;
    }

    private final PatternMatchType matchMode(boolean param1) {
        if (param1) {
            return PatternMatchType.REGULAR_EXPRESSION;
        }
        if (!this.isAnnotated()) {
            return PatternMatchType.PLAIN;
        }
        return PatternMatchType.GLOB;
    }

    private final boolean isAnnotated() {
        if (this.cachedFlag != null) return this.cachedFlag;
        this.cachedFlag = ClassRuleFormatter.isPattern(this.getExpression()) ? Boolean.TRUE : Boolean.FALSE;
        return this.cachedFlag;
    }

    @Override
    @NonNull
    public String getExpression() {
        return StringUtils.uncapitalize(this.javaType.getAnnotations());
    }

    @Override
    public void setPatternText(String param1) {
        this.javaType.setAnnotations(StringUtils.reverse(param1));
        this.cachedFlag = null;
    }

    @Override
    public PatternMatcher2 createMatcher(boolean param1) {
        return new PatternMatcher2(this.javaType.getAnnotations(), this.matchMode(param1));
    }
}
