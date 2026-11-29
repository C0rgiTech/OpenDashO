package com.preemptive.dasho;

import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.RuleFilter;

public final class NonEmptyFilter
extends RuleFilter {
    public static final RuleFilter INSTANCE = new NonEmptyFilter();

    private NonEmptyFilter() {
        super(true, false);
    }

    @Override
    public boolean includeClass(ClassModelInfo param1) {
        return super.includeClass(param1) && !param1.isAnnotation();
    }
}

