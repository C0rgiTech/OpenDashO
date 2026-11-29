package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstrumentationResponse;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.TamperResponse;
import java.util.List;

public class TamperResponsePolicy
extends AbstractInstrumentationResponse {
    public TamperResponsePolicy() {
        super(AbstractInstrumentationResponse.ResponseKind.ROOT);
    }

    public TamperResponsePolicy(TamperResponse param1, MatchPlacement param2, String param3, String param4, List<CheckLocationTypeAdapter> param5) {
        super(AbstractInstrumentationResponse.ResponseKind.ROOT, param1, param2, param3, param4, param5);
    }
}

