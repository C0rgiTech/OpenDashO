package com.preemptive.dasho;

import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.RuleCheckDescriptor;
import com.preemptive.dasho.RuleFilter;

public final class InternalNameFilter
extends RuleFilter {
    public InternalNameFilter() {
        super(true, false, false, false);
    }

    @Override
    public boolean accept(RuleCheckDescriptor param1) {
        return !param1.getName().startsWith("<");
    }

    @Override
    public boolean includeClass(ClassModelInfo param1) {
        return super.includeClass(param1) && !param1.isAnnotation();
    }
}

