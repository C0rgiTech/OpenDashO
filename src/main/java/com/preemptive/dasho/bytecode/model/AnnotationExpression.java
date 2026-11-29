package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.PatternMatcher2;

public interface AnnotationExpression {
    public PatternMatcher2 createMatcher(boolean var1);

    public void setPatternText(String var1);

    @NonNull
    public String getExpression();
}
