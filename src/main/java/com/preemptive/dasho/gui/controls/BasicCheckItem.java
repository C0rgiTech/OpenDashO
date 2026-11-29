package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.AbstractInjectableRule;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.project.rules.MatchPlacement;
import com.preemptive.dasho.engine.protection.TamperResponse;
import java.util.List;

public class BasicCheckItem
extends AbstractInjectableRule {
    public BasicCheckItem() {
        super(AbstractInjectableRule.InjectableKind.DEBUGGING_CHECK);
    }

    public BasicCheckItem(TamperResponse param1, MatchPlacement param2, boolean param3, String param4, String param5, List<CheckLocationTypeAdapter> param6) {
        super(AbstractInjectableRule.InjectableKind.DEBUGGING_CHECK, param1, param2, param3, param4, param5, param6);
    }
}
