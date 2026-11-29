package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.gui.controls.ClassModelInfo;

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
