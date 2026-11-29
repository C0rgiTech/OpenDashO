package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.bytecode.asm.DebugCheckInjector;
import com.preemptive.dasho.bytecode.asm.DebuggerCheckInjector;
import com.preemptive.dasho.bytecode.asm.InstrumentationGeneratorAdapter;

public abstract class DebuggingCheck
extends DebugCheckInjector {
    private final DebuggingResponse checkContext = new DebuggingResponse();

    public static DebuggingCheck configureRule(ShelfLifeTarget param0) {
        if (param0 == ShelfLifeTarget.ANDROID) {
            return new DebuggerCheckInjector();
        }
        if (param0 == ShelfLifeTarget.JAVA) {
            return new RuntimeArgumentsMethodAdapter();
        }
        return null;
    }

    public DebuggingCheck() {
        super("DebuggingCheck", true);
    }

    @Override
    public void applyRule(InstrumentationGeneratorAdapter param1) {
        super.applyRule(param1);
        this.checkContext.applyRule(param1);
    }
}
