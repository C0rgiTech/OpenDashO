package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInjectableRule;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.TamperResponse;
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

