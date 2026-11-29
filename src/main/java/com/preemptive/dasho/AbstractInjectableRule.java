package com.preemptive.dasho;

import com.preemptive.annotation.instrumentation.DebugEnabledCheck;
import com.preemptive.annotation.instrumentation.DebuggingCheck;
import com.preemptive.annotation.instrumentation.EmulatorCheck;
import com.preemptive.annotation.instrumentation.HookCheck;
import com.preemptive.annotation.instrumentation.RootCheck;
import com.preemptive.annotation.instrumentation.ShelfLifeCheck;
import com.preemptive.annotation.instrumentation.TamperCheck;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.ProjectStepModel;
import com.preemptive.dasho.TamperResponse;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

public abstract class AbstractInjectableRule
extends ProjectStepModel {
    private final InjectableKind kind;

    public AbstractInjectableRule(InjectableKind param1) {
        this.kind = param1;
        this.where = MatchPlacement.BEGINNING;
        this.response = TamperResponse.NONE;
    }

    public AbstractInjectableRule(InjectableKind param1, MatchPlacement param2, boolean param3, String param4, String param5, List<CheckLocationTypeAdapter> param6) {
        this(param1, TamperResponse.NONE, param2, param3, param4, param5, param6);
    }

    public AbstractInjectableRule(InjectableKind param1, TamperResponse param2, MatchPlacement param3, String param4, List<CheckLocationTypeAdapter> param5) {
        this(param1, param2, param3, false, null, param4, param5);
    }

    public AbstractInjectableRule(InjectableKind param1, TamperResponse param2, MatchPlacement param3, boolean param4, String param5, String param6, List<CheckLocationTypeAdapter> param7) {
        this(param1);
        this.response = param2;
        this.where = param3;
        this.sendMessage = param4;
        this.name = param5;
        this.action = param6;
        this.items = param7;
        Iterator<CheckLocationTypeAdapter> v8 = param7.iterator();
        while (v8.hasNext()) {
            CheckLocationTypeAdapter v9 = v8.next();
            v9.setCheckList(this);
        }
        return;
    }

    public InjectableKind getKind() {
        return this.kind;
    }

    @Override
    public String getDisplayName() {
        return this.kind.toString();
    }

    public String getAction() {
        return this.action;
    }

    @Override
    public void setAction(String param1) {
        this.action = param1;
    }

    @Override
    public Properties getProperties() {
        Properties v1 = super.getProperties();
        if (this.action != null) {
            v1.setProperty("action", this.action);
        }
        return v1;
    }

    public static enum InjectableKind {
        TAMPER_CHECK(TamperCheck.class.getSimpleName()),
        DEBUGGING_CHECK(DebuggingCheck.class.getSimpleName()),
        DEBUG_ENABLED_CHECK(DebugEnabledCheck.class.getSimpleName()),
        SHELF_LIFE_CHECK(ShelfLifeCheck.class.getSimpleName()),
        ROOT_CHECK(RootCheck.class.getSimpleName()),
        EMULATOR_CHECK(EmulatorCheck.class.getSimpleName()),
        HOOK_CHECK(HookCheck.class.getSimpleName());

        private final String displayName;

        private InjectableKind(String param3) {
            this.displayName = param3;
        }

        public String toString() {
            return this.displayName;
        }
    }
}

