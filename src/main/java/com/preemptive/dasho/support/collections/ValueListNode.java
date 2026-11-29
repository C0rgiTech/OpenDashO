package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.project.rules.AbstractInstrumentationResponse;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.project.rules.MatchPlacement;
import com.preemptive.dasho.engine.protection.TamperResponse;
import java.util.List;

public class ValueListNode
extends AbstractInstrumentationResponse {
    public ValueListNode() {
        super(AbstractInstrumentationResponse.ResponseKind.DEBUG_ENABLED);
    }

    public ValueListNode(TamperResponse param1, MatchPlacement param2, boolean param3, String param4, String param5, String param6, List<CheckLocationTypeAdapter> param7) {
        super(AbstractInstrumentationResponse.ResponseKind.DEBUG_ENABLED, param1, param2, param3, param4, param5, param6, param7);
    }
}
