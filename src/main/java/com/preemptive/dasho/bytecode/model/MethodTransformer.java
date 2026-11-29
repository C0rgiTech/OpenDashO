package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.engine.ClassMemberCollector;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;

public interface MethodTransformer {
    public boolean shouldTransformMethod(BytecodeMethodModel var1);

    public boolean apply(ClassMemberCollector var1, ClassInfo var2, BytecodeMethodModel var3, MethodNodeList var4);
}
