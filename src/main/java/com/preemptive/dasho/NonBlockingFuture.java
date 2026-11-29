package com.preemptive.dasho;

import com.preemptive.dasho.AbstractMemberMatcher;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.MethodNodeList;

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

