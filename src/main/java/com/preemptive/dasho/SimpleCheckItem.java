package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInjectableRule;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.TamperResponse;
import java.util.List;

public class SimpleCheckItem
extends AbstractInjectableRule {
    public SimpleCheckItem() {
        super(AbstractInjectableRule.InjectableKind.DEBUG_ENABLED_CHECK);
    }

    public SimpleCheckItem(TamperResponse param1, MatchPlacement param2, boolean param3, String param4, String param5, List<CheckLocationTypeAdapter> param6) {
        super(AbstractInjectableRule.InjectableKind.DEBUG_ENABLED_CHECK, param1, param2, param3, param4, param5, param6);
    }
}

