package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.support.logging.LogDispatcher;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.model.MethodTransformer;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import java.util.List;

public abstract class AbstractLocalVariableRemover
implements MethodTransformer {
    private final boolean keepLocalVariableNames;
    private final boolean keepParameterNames;
    public final LogPrintStream log;
    public final List<? extends ClassModel<?>> requiredAttributes;
    public final List<? extends ClassModel<?>> optionalAttributes;
    private final boolean controlFlowEnabled;
    private static final boolean assertionsDisabled = !AbstractLocalVariableRemover.class.desiredAssertionStatus();

    public AbstractLocalVariableRemover(ProjectConfig param1, LogPrintStream param2) {
        if (!assertionsDisabled) {
            if (param1 == null) throw new AssertionError();
            if (!param1.isLicensingEnabled()) {
                throw new AssertionError();
            }
        }
        this.requiredAttributes = param1.getClassEntries();
        this.optionalAttributes = param1.getFilteredRemovalEntries();
        this.keepLocalVariableNames = !param1.getMappingConfig().isLocalVariablesIncluded();
        this.keepParameterNames = !param1.getMappingConfig().isLocalVariableTypesIncluded();
        this.controlFlowEnabled = param1.isMappingDisabled();
        this.log = param2;
    }

    public void process(BytecodeMethodModel param1) {
        if ((this.keepLocalVariableNames || this.keepParameterNames) && !this.controlFlowEnabled) {
            LogDispatcher.getInstance().addListener(new UnsupportedFormatException("Local variable names are configured to be kept, but have been removed from methods for which control flow is enabled. Method parameter names have been retained."));
        }
        if (this.keepLocalVariableNames) {
            param1.clearFrames();
        } else {
            param1.removeLocalVariables();
        }
        param1.removeLocalVariableTypes();
    }

    @Override
    public boolean shouldTransformMethod(BytecodeMethodModel param1) {
        return !param1.isAbstract() && !param1.isNative() && param1.getAttributes() != null && AbstractPatternRule.matchesAnyEntry(this.requiredAttributes, this.optionalAttributes, param1);
    }
}
