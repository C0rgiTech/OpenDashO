package com.preemptive.dasho.engine;

import com.preemptive.dasho.engine.protection.AndroidHookCheck;
import com.preemptive.dasho.engine.protection.CertificateCheckMethodBuilder;
import com.preemptive.dasho.engine.protection.DebugEnabledCheck;
import com.preemptive.dasho.engine.protection.DebugEnabledResponse;
import com.preemptive.dasho.engine.protection.DebuggingCheck;
import com.preemptive.dasho.engine.protection.DebuggingResponse;
import com.preemptive.dasho.engine.protection.EmulatorCheckMethodBuilder;
import com.preemptive.dasho.engine.protection.EmulatorDetectionResponse;
import com.preemptive.dasho.engine.protection.HookDetectionResponse;
import com.preemptive.dasho.engine.protection.InsnRewriteState;
import com.preemptive.dasho.engine.protection.RootDetectionResponse;
import com.preemptive.dasho.engine.protection.ShelfLifeCheckInstrumentor;
import com.preemptive.dasho.engine.protection.ShelfLifeTarget;
import com.preemptive.dasho.engine.protection.ShelfLifeTransformFactory;
import com.preemptive.dasho.engine.protection.TamperCheckInjector;
import com.preemptive.dasho.engine.protection.TamperResponseCheck;

public class TransformerProvider
implements ShelfLifeTransformFactory {
    @Override
    public InsnRewriteState[] createTransforms(ShelfLifeTarget param1) {
        return new InsnRewriteState[]{TamperCheckInjector.forTarget(param1), new TamperResponseCheck(), DebuggingCheck.configureRule(param1), new DebuggingResponse(), DebugEnabledCheck.configureRule(param1), new DebugEnabledResponse(), ShelfLifeCheckInstrumentor.create(), new CertificateCheckMethodBuilder(), new RootDetectionResponse(), new EmulatorCheckMethodBuilder(), new EmulatorDetectionResponse(), new AndroidHookCheck(), new HookDetectionResponse()};
    }
}
