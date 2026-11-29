package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInjectableRule;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.TamperResponse;
import java.util.List;
import java.util.Properties;

public class FridaDetectionConfig
extends AbstractInjectableRule {
    private Integer logLevel;

    public FridaDetectionConfig() {
        super(AbstractInjectableRule.InjectableKind.HOOK_CHECK);
    }

    public FridaDetectionConfig(TamperResponse param1, MatchPlacement param2, String param3, List<CheckLocationTypeAdapter> param4) {
        super(AbstractInjectableRule.InjectableKind.HOOK_CHECK, param1, param2, param3, param4);
    }

    @Override
    public Properties getProperties() {
        Properties v1 = super.getProperties();
        if (this.logLevel != null) {
            v1.setProperty("fridaDetectionLogLevel", Integer.toString(this.logLevel));
        }
        return v1;
    }
}

