package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.project.rules.AbstractInstrumentationResponse;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.project.rules.MatchPlacement;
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
