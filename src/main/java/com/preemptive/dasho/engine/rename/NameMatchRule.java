package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.model.AnnotationExpression;
import com.preemptive.dasho.bytecode.model.MemberSource;
import com.preemptive.dasho.project.model.PatternMatcher;
import com.preemptive.dasho.dox.model.FieldType;

public abstract class NameMatchRule<T extends FieldType>
extends PatternMatcher<T> {
    public NameMatchRule(T param1) {
        super(param1);
    }

    public boolean matches(boolean param1, MemberSource param2) {
        String v3 = param2.getName2();
        boolean v4 = param1 || this.hasPattern() ? this.compilePattern(param1).matcher(v3).matches() : this.getName().equals(v3);
        if (!v4) return false;
        if (this.getModifiers().accept(param2.getSize())) {
            AnnotationExpression v5 = this.getJavaType();
            if (v5 != null) return v5.createMatcher(param1).matches(param2);
            return true;
        }
        return false;
    }
}
