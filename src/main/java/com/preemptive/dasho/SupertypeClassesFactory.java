package com.preemptive.dasho;

import com.preemptive.dasho.AdapterFactory;
import com.preemptive.dasho.ObfuscationStep;
import com.preemptive.dasho.SupertypeClassesRow;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.SupertypeClassesType;

public class SupertypeClassesFactory
implements AdapterFactory<SupertypeClassesType, SupertypeClassesRow> {
    private ObjectFactory objectFactory;

    public SupertypeClassesFactory(ObjectFactory param1) {
        this.objectFactory = param1;
    }

    @Override
    public SupertypeClassesRow create(SupertypeClassesType param1, ObfuscationStep param2) {
        return new SupertypeClassesRow(param1, this.objectFactory, param2);
    }

    public SupertypeClassesRow create(ObfuscationStep param1) {
        return new SupertypeClassesRow(this.objectFactory.createSupertypeClassesType(), this.objectFactory, param1);
    }
}

