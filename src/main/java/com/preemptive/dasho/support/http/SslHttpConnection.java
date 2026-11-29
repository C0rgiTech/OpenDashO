package com.preemptive.dasho.support.http;

import com.preemptive.dasho.project.rules.AbstractInjectableRule;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.project.rules.MatchPlacement;
import com.preemptive.dasho.engine.protection.TamperResponse;
import java.util.List;

public class SslHttpConnection
extends AbstractInjectableRule {
    public SslHttpConnection() {
        super(AbstractInjectableRule.InjectableKind.EMULATOR_CHECK);
    }

    public SslHttpConnection(TamperResponse param1, MatchPlacement param2, String param3, List<CheckLocationTypeAdapter> param4) {
        super(AbstractInjectableRule.InjectableKind.EMULATOR_CHECK, param1, param2, param3, param4);
    }
}
