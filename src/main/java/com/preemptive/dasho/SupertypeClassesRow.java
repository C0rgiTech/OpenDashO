package com.preemptive.dasho;

import com.preemptive.dasho.ObfuscationStep;
import com.preemptive.dasho.SupertypeClassesEditor;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.SupertypeClassesType;

public class SupertypeClassesRow
extends SupertypeClassesEditor<SupertypeClassesType> {
    private final ObfuscationStep obfuscationStep;

    public SupertypeClassesRow(SupertypeClassesType param1, ObjectFactory param2, ObfuscationStep param3) {
        super(param1, param2);
        this.obfuscationStep = param3;
    }

    @Override
    public void applyJavaType(SupertypeClassesType param1, ObjectFactory param2) {
        this.initialize(param1, param2);
    }

    @Override
    public boolean isEnabled() {
        return this.obfuscationStep.isApplicable();
    }
}

