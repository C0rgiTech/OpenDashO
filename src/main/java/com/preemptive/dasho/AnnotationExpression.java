package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PatternMatcher2;

public interface AnnotationExpression {
    public PatternMatcher2 createMatcher(boolean var1);

    public void setPatternText(String var1);

    @NonNull
    public String getExpression();
}

