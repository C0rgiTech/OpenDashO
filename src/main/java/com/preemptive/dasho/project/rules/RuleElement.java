package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.engine.protection.TamperResponse;
import java.util.List;

public class RuleElement
extends AbstractInstrumentationResponse {
    public RuleElement() {
        super(AbstractInstrumentationResponse.ResponseKind.DEBUGGING);
    }

    public RuleElement(TamperResponse param1, MatchPlacement param2, boolean param3, String param4, String param5, String param6, List<CheckLocationTypeAdapter> param7) {
        super(AbstractInstrumentationResponse.ResponseKind.DEBUGGING, param1, param2, param3, param4, param5, param6, param7);
    }
}
