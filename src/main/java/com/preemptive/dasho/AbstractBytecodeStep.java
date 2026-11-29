package com.preemptive.dasho;

import com.preemptive.dasho.AbstractCheckAdapter;
import com.preemptive.dasho.AndroidPackageManagerInjector;
import com.preemptive.dasho.EdgeWeight;
import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.MemberSignature;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.TamperResponse;
import com.preemptive.dasho.TaskProgressReporter;
import java.util.List;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;

public abstract class AbstractBytecodeStep
extends AbstractCheckAdapter {
    public final AndroidPackageManagerInjector context;
    private int injectionCount;
    private Label insertLabel;
    private final boolean required;

    public AbstractBytecodeStep(String param1, boolean param2) {
        super(param1, true);
        this.required = param2;
        this.context = new AndroidPackageManagerInjector(param1);
    }

    public abstract List<Messages> getMessages();

    public abstract void initialize(MemberSignature var1, TamperResponse var2);

    @Override
    public boolean isInjectionEnabled() {
        if (!super.isInjectionEnabled()) {
            return false;
        }
        if (!this.isStaticContext()) {
            this.visitVarInsnName(String.format(LOG_TAG_PREFIX, this.stringEncryptionClassName));
            return false;
        }
        if (this.required) {
            return this.context.prepare();
        }
        return true;
    }

    @Override
    public void generateInjection() {
        if (!this.isInjectionEnabled()) {
            this.reportSkippedAction();
            return;
        }
        this.buildProbe((param1, param2) -> {
            this.insertLabel = this.newLabelRef();
            this.injectionCount = this.pushDouble(0.0);
            Type v3 = this.getMethodReturnType();
            int v4 = -1;
            TaskProgressReporter.reportError(Messages.INJECTION_USED);
            for (Messages v6 : this.getMessages()) {
                TaskProgressReporter.reportError(v6);
            }
            if (v3 != null && v3 != Type.VOID_TYPE) {
                v4 = this.getLocalIndex(v3);
                this.setLocalType(v4, v3);
            }
            this.initialize(param1, param2);
            this.logWarning(param1, param2);
            this.markLabel(this.insertLabel);
            if (v4 == -1) return;
            this.getLocalType(v4, v3);
        });
    }

    @Override
    public void applyRule(InstrumentationGeneratorAdapter param1) {
        super.applyRule(param1);
        this.context.applyRule(param1);
    }

    public void record(AbstractCheckAdapter.Polarity param1, EdgeWeight param2) {
        this.recordLabel(param1, null, param2);
    }

    public void recordLabel(AbstractCheckAdapter.Polarity param1, Label param2, EdgeWeight param3) {
        Label v4 = this.newLabelRef();
        this.visitLineNumber(param1 == AbstractCheckAdapter.Polarity.POSITIVE ? 153 : 154, v4);
        this.recordError(param3);
        if (param2 != null) {
            this.visitJump(param2);
        }
        this.markLabel(v4);
    }

    public void recordError(EdgeWeight param1) {
        this.getLocalType(this.injectionCount, Type.DOUBLE_TYPE);
        this.pushDoubleValue(param1.getWeight());
        this.storeLocal(96, Type.DOUBLE_TYPE);
        AbstractBytecodeStep abstractBytecodeStep = this;
        abstractBytecodeStep.setLocalType(abstractBytecodeStep.injectionCount, Type.DOUBLE_TYPE);
    }

    private final void logWarning(MemberSignature param1, TamperResponse param2) {
        Label v3 = this.newLabelRef();
        this.getLocalType(this.injectionCount, Type.DOUBLE_TYPE);
        this.pushDoubleValue(100.0);
        if (logMode.isEnabled()) {
            int v4 = this.newLocal(Type.DOUBLE_TYPE);
            this.pushStringWithArgs(this.stringEncryptionClassName + " score total:%.15f threshold:%.15f ...", new Integer[]{this.injectionCount, v4});
        }
        this.visitTypeInsn(Type.DOUBLE_TYPE, 155, v3);
        this.pushStringWithArgs("... TRIGGERED", new Integer[0]);
        AbstractBytecodeStep abstractBytecodeStep = this;
        abstractBytecodeStep.visitProbeWithLabel(abstractBytecodeStep.insertLabel, param1, param2);
        this.markLabel(v3);
        this.pushStringWithArgs("... not triggered", new Integer[0]);
        this.visitProbe(param1);
    }
}

