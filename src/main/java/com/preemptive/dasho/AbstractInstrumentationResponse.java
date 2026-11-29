package com.preemptive.dasho;

import com.preemptive.annotation.instrumentation.DebugEnabledResponse;
import com.preemptive.annotation.instrumentation.DebuggingResponse;
import com.preemptive.annotation.instrumentation.EmulatorResponse;
import com.preemptive.annotation.instrumentation.HookResponse;
import com.preemptive.annotation.instrumentation.RootResponse;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.ProjectStepModel;
import com.preemptive.dasho.TamperResponse;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

public abstract class AbstractInstrumentationResponse
extends ProjectStepModel {
    private final ResponseKind kind;
    private String probability;

    public AbstractInstrumentationResponse(ResponseKind param1) {
        this.kind = param1;
        this.where = MatchPlacement.BEGINNING;
        this.response = TamperResponse.NONE;
    }

    public AbstractInstrumentationResponse(ResponseKind param1, TamperResponse param2, MatchPlacement param3, String param4, String param5, List<CheckLocationTypeAdapter> param6) {
        this(param1, param2, param3, false, null, param4, param5, param6);
    }

    public AbstractInstrumentationResponse(ResponseKind param1, TamperResponse param2, MatchPlacement param3, boolean param4, String param5, String param6, String param7, List<CheckLocationTypeAdapter> param8) {
        this(param1);
        this.response = param2;
        this.where = param3;
        this.action = param6;
        this.probability = param7;
        this.items = param8;
        this.sendMessage = param4;
        this.name = param5;
        Iterator<CheckLocationTypeAdapter> v9 = param8.iterator();
        while (v9.hasNext()) {
            CheckLocationTypeAdapter v10 = v9.next();
            v10.setCheckList(this);
        }
        return;
    }

    public ResponseKind getKind() {
        return this.kind;
    }

    public String getSource() {
        return this.action;
    }

    public void setSource(String param1) {
        this.action = param1;
    }

    public String getProbability() {
        return this.probability;
    }

    public void setProbability(String param1) {
        this.probability = param1;
    }

    @Override
    public String getDisplayName() {
        return this.kind.toString();
    }

    @Override
    public Properties getProperties() {
        Properties v1 = super.getProperties();
        if (this.action != null) {
            v1.setProperty("source", this.action);
        }
        if (this.probability == null) {
            return v1;
        }
        v1.setProperty("probability", this.probability);
        return v1;
    }

    @Override
    public void setProperty(String param1, String param2) {
        int v3 = -1;
        switch (param1.hashCode()) {
            case -1290561483: {
                if (!param1.equals("probability")) break;
                v3 = 0;
                break;
            }
        }
        switch (v3) {
            case 0: {
                this.setProbability(param2);
                return;
            }
        }
        super.setProperty(param1, param2);
    }

    public static enum ResponseKind {
        DEBUGGING(com.preemptive.annotation.instrumentation.TamperResponse.class.getSimpleName()),
        DEBUG_ENABLED(DebuggingResponse.class.getSimpleName()),
        TAMPER(DebugEnabledResponse.class.getSimpleName()),
        EMULATOR(RootResponse.class.getSimpleName()),
        HOOK(EmulatorResponse.class.getSimpleName()),
        ROOT(HookResponse.class.getSimpleName());

        private String label;

        private ResponseKind(String param3) {
            this.label = param3;
        }

        public String toString() {
            return this.label;
        }
    }
}

