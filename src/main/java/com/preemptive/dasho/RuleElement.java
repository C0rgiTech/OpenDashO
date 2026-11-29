package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstrumentationResponse;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.TamperResponse;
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

