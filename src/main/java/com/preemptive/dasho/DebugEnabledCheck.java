package com.preemptive.dasho;

import com.preemptive.dasho.AdbDebuggingCheckInjector;
import com.preemptive.dasho.DebugCheckInjector;
import com.preemptive.dasho.DebugEnabledResponse;
import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.RuntimeArgumentsInjector;
import com.preemptive.dasho.ShelfLifeTarget;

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

