package com.preemptive.dasho;

import com.preemptive.dasho.AndroidHookCheck;
import com.preemptive.dasho.CertificateCheckMethodBuilder;
import com.preemptive.dasho.DebugEnabledCheck;
import com.preemptive.dasho.DebugEnabledResponse;
import com.preemptive.dasho.DebuggingCheck;
import com.preemptive.dasho.DebuggingResponse;
import com.preemptive.dasho.EmulatorCheckMethodBuilder;
import com.preemptive.dasho.EmulatorDetectionResponse;
import com.preemptive.dasho.HookDetectionResponse;
import com.preemptive.dasho.InsnRewriteState;
import com.preemptive.dasho.RootDetectionResponse;
import com.preemptive.dasho.ShelfLifeCheckInstrumentor;
import com.preemptive.dasho.ShelfLifeTarget;
import com.preemptive.dasho.ShelfLifeTransformFactory;
import com.preemptive.dasho.TamperCheckInjector;
import com.preemptive.dasho.TamperResponseCheck;

public class TransformerProvider
implements ShelfLifeTransformFactory {
    @Override
    public InsnRewriteState[] createTransforms(ShelfLifeTarget param1) {
        return new InsnRewriteState[]{TamperCheckInjector.forTarget(param1), new TamperResponseCheck(), DebuggingCheck.configureRule(param1), new DebuggingResponse(), DebugEnabledCheck.configureRule(param1), new DebugEnabledResponse(), ShelfLifeCheckInstrumentor.create(), new CertificateCheckMethodBuilder(), new RootDetectionResponse(), new EmulatorCheckMethodBuilder(), new EmulatorDetectionResponse(), new AndroidHookCheck(), new HookDetectionResponse()};
    }
}

