package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassMemberCollector;
import com.preemptive.dasho.MethodNodeList;

public interface MethodTransformer {
    public boolean shouldTransformMethod(BytecodeMethodModel var1);

    public boolean apply(ClassMemberCollector var1, ClassInfo var2, BytecodeMethodModel var3, MethodNodeList var4);
}

