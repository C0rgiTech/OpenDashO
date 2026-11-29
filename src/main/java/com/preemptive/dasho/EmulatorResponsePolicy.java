package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstrumentationResponse;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.TamperResponse;
import java.util.List;

public class EmulatorResponsePolicy
extends AbstractInstrumentationResponse {
    public EmulatorResponsePolicy() {
        super(AbstractInstrumentationResponse.ResponseKind.HOOK);
    }

    public EmulatorResponsePolicy(TamperResponse param1, MatchPlacement param2, String param3, String param4, List<CheckLocationTypeAdapter> param5) {
        super(AbstractInstrumentationResponse.ResponseKind.HOOK, param1, param2, param3, param4, param5);
    }
}

