package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;

public class BlockingFuture
extends AbstractMemberMatcher {
    public BlockingFuture(BytecodeMethodModel param1, MethodNodeList param2) {
        super(param1, param2, true);
    }

    public void awaitCompletion() {
        while (!this.hasFailed()) {
        }
    }
}
