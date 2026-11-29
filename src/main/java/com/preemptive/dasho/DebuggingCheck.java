package com.preemptive.dasho;

import com.preemptive.dasho.DebugCheckInjector;
import com.preemptive.dasho.DebuggerCheckInjector;
import com.preemptive.dasho.DebuggingResponse;
import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.RuntimeArgumentsMethodAdapter;
import com.preemptive.dasho.ShelfLifeTarget;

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

