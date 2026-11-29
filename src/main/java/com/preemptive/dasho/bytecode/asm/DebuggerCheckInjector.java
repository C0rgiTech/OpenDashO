package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.engine.protection.DebuggingCheck;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.engine.TaskProgressReporter;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;

public final class DebuggerCheckInjector
extends DebuggingCheck {
    private static final Type DEBUGGER_CLASS = Type.getType("Landroid/os/Debug;");

    @Override
    public void recordCheckRange(Label param1, Label param2) {
        TaskProgressReporter.reportError(Messages.ANDROID_DEBUGGING_CHECK);
        this.invokeWithArgs(-1, DEBUGGER_CLASS, "isDebuggerConnected", new BytecodeEmitter.ArgumentEmitter[0]);
        this.throwException(BOOLEAN_TYPE);
        this.invokeSpecial(BOOLEAN_TYPE, ANDROID_LOG_I_METHOD);
        int v3 = this.getLocalIndex(Type.INT_TYPE);
        this.setLocalType(v3, Type.INT_TYPE);
        this.getLocalType(v3, Type.INT_TYPE);
        this.visitLineNumber(153, param1);
        this.visitJump(param2);
    }
}
