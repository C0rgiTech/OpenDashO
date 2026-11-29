package com.preemptive.dasho.project.model;

import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.dox.model.CheckLocationType;
import com.preemptive.dasho.dox.model.ObjectFactory;

public class CheckLocationFactory
implements AdapterFactory<CheckLocationType, CheckLocationTypeAdapter> {
    private final ObjectFactory objectFactory;

    public CheckLocationFactory(ObjectFactory param1) {
        this.objectFactory = param1;
    }

    @Override
    public CheckLocationTypeAdapter create(CheckLocationType param1, ObfuscationStep param2) {
        return new CheckLocationTypeAdapter(param1, this.objectFactory);
    }

    public CheckLocationTypeAdapter create(ObfuscationStep param1) {
        return new CheckLocationTypeAdapter(this.objectFactory.createCheckLocationType(), this.objectFactory);
    }
}
