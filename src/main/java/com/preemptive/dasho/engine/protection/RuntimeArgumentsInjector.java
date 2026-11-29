package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.bytecode.asm.BytecodeEmitter;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.engine.TaskProgressReporter;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public class RuntimeArgumentsInjector
extends DebugEnabledCheck {
    public static final Type RUNTIME_MX_BEAN_TYPE = Type.getTypeFromClass(RuntimeMXBean.class);
    public static final Method GET_INPUT_ARGUMENTS = new Method("getInputArguments", LIST_TYPE, NO_ARG_TYPES);
    public static final Type MANAGEMENT_FACTORY_TYPE = Type.getTypeFromClass(ManagementFactory.class);
    public static final Method GET_RUNTIME_MX_BEAN = new Method("getRuntimeMXBean", RUNTIME_MX_BEAN_TYPE, NO_ARG_TYPES);
    private static final Method TO_STRING = new Method("toString", STRING_TYPE, NO_ARG_TYPES);
    private static final Method INDEX_OF = new Method("indexOf", Type.INT_TYPE, new Type[]{STRING_TYPE});

    @Override
    public void recordCheckRange(Label param1, Label param2) {
        TaskProgressReporter.reportError(Messages.DEBUG_ENABLED_CHECK);
        this.invokeWithArgs(-1, MANAGEMENT_FACTORY_TYPE, "getRuntimeMXBean", new BytecodeEmitter.ArgumentEmitter[0]);
        int v3 = this.getLocalIndex(RUNTIME_MX_BEAN_TYPE);
        this.setLocalType(v3, RUNTIME_MX_BEAN_TYPE);
        this.invokeWithArgs(v3, RUNTIME_MX_BEAN_TYPE, "getInputArguments", new BytecodeEmitter.ArgumentEmitter[0]);
        int v4 = this.getLocalIndex(LIST_TYPE);
        this.setLocalType(v4, LIST_TYPE);
        this.invokeWithArgs(v4, OBJECT_TYPE, "toString", new BytecodeEmitter.ArgumentEmitter[0]);
        this.throwException(STRING_TYPE);
        v3 = this.getLocalIndex(STRING_TYPE);
        this.setLocalType(v3, STRING_TYPE);
        this.getLocalType(v3, STRING_TYPE);
        this.ldcString("-agentlib:jdwp");
        this.invokeSpecial(STRING_TYPE, INDEX_OF);
        this.visitLineNumber(156, param2);
        this.getLocalType(v3, STRING_TYPE);
        this.ldcString("-Xrunjdwp");
        this.invokeSpecial(STRING_TYPE, INDEX_OF);
        this.visitLineNumber(156, param2);
        this.visitJump(param1);
    }
}
