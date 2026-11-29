package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.bytecode.asm.BytecodeEmitter;

public abstract class UnsupportedServiceHandler
extends BytecodeEmitter {
    public UnsupportedServiceHandler() {
        this("ignored");
    }

    public UnsupportedServiceHandler(String param1) {
        super(param1);
    }

    @Override
    public final void generateInjection() {
        this.visitVarInsnName("Internal inconsistency, this should never be called directly");
    }
}
