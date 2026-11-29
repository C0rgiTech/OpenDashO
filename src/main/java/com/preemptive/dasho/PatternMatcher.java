package com.preemptive.dasho;

import com.preemptive.dasho.AbstractJavaMember;
import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.dox.model.JavaType;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public abstract class PatternMatcher<T extends JavaType>
extends AbstractJavaMember<T> {
    private Pattern pattern;

    public PatternMatcher(T param1) {
        super(param1);
    }

    public final Pattern compilePattern(boolean param1) throws PatternSyntaxException {
        if (this.pattern == null) {
            if (param1) {
                this.pattern = Pattern.compile(this.getName());
            } else if (this.hasPattern()) {
                this.pattern = Pattern.compile(ClassRuleFormatter.globToRegex(this.getName(), ClassRuleFormatter.WildcardPattern.ANY));
            }
        }
        return this.pattern;
    }

    @Override
    public void invalidateIgnoredCache() {
        super.invalidateIgnoredCache();
        this.pattern = null;
    }
}

