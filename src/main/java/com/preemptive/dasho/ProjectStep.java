package com.preemptive.dasho;

import com.preemptive.dasho.PatternSpec;
import java.util.Set;

public interface ProjectStep {
    public boolean isEnabled();

    public void execute();

    public Set<PatternSpec> collectSupertypeExpressions();
}

