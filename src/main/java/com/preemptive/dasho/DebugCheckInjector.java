package com.preemptive.dasho;

import com.preemptive.dasho.AbstractCheckAdapter;
import com.preemptive.dasho.MemberSignature;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.TamperResponse;
import com.preemptive.dasho.TaskProgressReporter;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;

public abstract class DebugCheckInjector
extends AbstractCheckAdapter {
    public DebugCheckInjector(String param1, boolean param2) {
        super(param1, param2);
    }

    public abstract void recordCheckRange(Label var1, Label var2);

    @Override
    public void generateInjection() {
        if (!this.isInjectionEnabled()) {
            return;
        }
        this.buildProbe(new AbstractCheckAdapter.ProbeAction(){

            @Override
            public void visitMember(MemberSignature param1, TamperResponse param2) {
                DebugCheckInjector.this.emitCheckCode(param1, param2);
            }
        });
    }

    public void emitCheckCode(MemberSignature param1, TamperResponse param2) {
        TaskProgressReporter.reportError(Messages.INJECTION_USED);
        TaskProgressReporter.reportError(Messages.DEBUG_USED);
        Type v3 = this.getMethodReturnType();
        Label v4 = this.newLabelRef();
        Label v5 = this.newLabelRef();
        Label v6 = this.newLabelRef();
        Label v7 = this.newLabelRef();
        Label v8 = this.newLabelRef();
        Label v9 = this.newLabelRef();
        int v10 = -1;
        this.visitTryCatchBlock(v4, v5, v6, "java/lang/Exception");
        if (v3 != null && v3 != Type.VOID_TYPE) {
            v10 = this.newLocalOfType(v3);
            this.setLocalType(v10, v3);
        }
        this.markLabel(v4);
        this.recordCheckRange(v7, v8);
        this.markLabel(v5);
        this.visitTypeConstant(OBJECT_TYPE);
        this.markLabel(v6);
        if (logMode.isEnabled()) {
            this.instrumentTimer();
        } else {
            this.logDashOMessage();
        }
        this.popValue();
        this.markLabel(v8);
        this.pushStringWithArgs("... TRIGGERED", new Integer[0]);
        this.visitProbeWithLabel(v9, param1, param2);
        this.markLabel(v7);
        this.pushStringWithArgs("... not triggered", new Integer[0]);
        this.visitProbe(param1);
        this.markLabel(v9);
        if (v10 != -1) {
            this.getLocalType(v10, v3);
        }
    }

    @Override
    public String getCheckName() {
        return "debugging check";
    }
}

