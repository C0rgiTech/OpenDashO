package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.model.MethodTransformer;
import com.preemptive.dasho.project.model.ProjectConfig;
import java.util.List;

public abstract class LoggedProjectTask
implements MethodTransformer {
    public final LogPrintStream logStream;
    public final ProjectConfig project;
    private final List<? extends ClassModel<?>> completedTaskNames;
    private final List<? extends ClassModel<?>> pendingTaskNames;

    public LoggedProjectTask(ProjectConfig param1, LogPrintStream param2) {
        assert (param1 != null && param1.isMethodRenamingEnabled());
        this.project = param1;
        this.logStream = param2;
        this.completedTaskNames = param1.getEntryPointEntries();
        this.pendingTaskNames = param1.getFilteredExcludeEntries();
    }

    @Override
    public final boolean shouldTransformMethod(BytecodeMethodModel param1) {
        return !param1.isAbstract() && !param1.isNative() && AbstractPatternRule.matchesAnyEntry(this.completedTaskNames, this.pendingTaskNames, param1);
    }
}
