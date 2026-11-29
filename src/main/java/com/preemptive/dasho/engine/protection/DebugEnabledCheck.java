package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.android.AdbDebuggingCheckInjector;
import com.preemptive.dasho.bytecode.asm.DebugCheckInjector;
import com.preemptive.dasho.bytecode.asm.InstrumentationGeneratorAdapter;

public abstract class DebugEnabledCheck
extends DebugCheckInjector {
    private final DebugEnabledResponse checkContext = new DebugEnabledResponse();

    public static DebugEnabledCheck configureRule(ShelfLifeTarget param0) {
        if (param0 == ShelfLifeTarget.ANDROID) {
            return new AdbDebuggingCheckInjector();
        }
        if (param0 != ShelfLifeTarget.JAVA) {
            return null;
        }
        return new RuntimeArgumentsInjector();
    }

    public DebugEnabledCheck() {
        super("DebugEnabledCheck", true);
    }

    @Override
    public void applyRule(InstrumentationGeneratorAdapter param1) {
        super.applyRule(param1);
        this.checkContext.applyRule(param1);
    }
}
