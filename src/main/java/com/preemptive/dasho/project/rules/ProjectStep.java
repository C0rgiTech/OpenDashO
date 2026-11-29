package com.preemptive.dasho.project.rules;

import java.util.Set;

public interface ProjectStep {
    public boolean isEnabled();

    public void execute();

    public Set<PatternSpec> collectSupertypeExpressions();
}
