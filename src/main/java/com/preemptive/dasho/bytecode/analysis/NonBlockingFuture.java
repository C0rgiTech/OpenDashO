package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;

public class NonBlockingFuture
extends AbstractMemberMatcher {
    public NonBlockingFuture(BytecodeMethodModel param1, MethodNodeList param2) {
        super(param1, param2, false);
    }

    public boolean isDone() {
        if (this.hasFailed()) return false;
        return true;
    }
}
