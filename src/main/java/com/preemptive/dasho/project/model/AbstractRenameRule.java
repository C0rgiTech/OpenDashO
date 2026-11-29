package com.preemptive.dasho.project.model;

import com.preemptive.dasho.bytecode.model.AnnotationExpression;
import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import com.preemptive.dasho.project.rules.NamedCheckable;
import com.preemptive.dasho.dox.model.JavaType;
import java.util.regex.Pattern;

public abstract class AbstractRenameRule<T extends JavaType>
extends PatternMatcher<T> {
    private Pattern ruleName;
    private Boolean compiledPattern;

    public AbstractRenameRule(T param1) {
        super(param1);
    }

    public abstract String getSignature();

    public final Pattern compilePattern2(boolean param1) {
        if (this.ruleName != null) return this.ruleName;
        if (param1) {
            this.ruleName = Pattern.compile(this.getSignature());
            return this.ruleName;
        }
        if (!this.isEnabled()) return this.ruleName;
        this.ruleName = Pattern.compile(ClassRuleFormatter.globToRegex(this.getSignature(), ClassRuleFormatter.WildcardPattern.SINGLE_TOKEN));
        return this.ruleName;
    }

    public final boolean isEnabled() {
        if (this.compiledPattern == null) {
        } else {
            return this.compiledPattern;
        }
        this.compiledPattern = ClassRuleFormatter.isPattern(this.getSignature()) ? Boolean.TRUE : Boolean.FALSE;
        return this.compiledPattern;
    }

    public final void reset() {
        this.compiledPattern = null;
        this.ruleName = null;
    }

    @Override
    public final String toString() {
        return this.getName() + "(" + this.getSignature() + ")";
    }

    public boolean matchesMethod(boolean param1, NamedCheckable param2) {
        String v3 = param2.getName2();
        boolean v4 = param1 || this.hasPattern() ? this.compilePattern(param1).matcher(v3).matches() : this.getName().equals(v3);
        if (!(v4 && this.matches(param1, param2) && this.getModifiers().accept(param2.getSize()))) {
            return false;
        }
        AnnotationExpression v5 = this.getJavaType();
        if (v5 == null) {
            return true;
        }
        return v5.createMatcher(param1).matches(param2);
    }

    private final boolean matches(boolean param1, NamedCheckable param2) {
        boolean bl;
        String v3 = param2.getMethodDescriptor();
        if (param1 || this.isEnabled()) {
            bl = this.compilePattern2(param1).matcher(v3).matches();
            return bl;
        }
        bl = this.getSignature().equals(v3);
        return bl;
    }
}
