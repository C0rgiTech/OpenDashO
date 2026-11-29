package com.preemptive.dasho;

import com.preemptive.dasho.AbstractMemberMatcher;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.MethodNodeList;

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

