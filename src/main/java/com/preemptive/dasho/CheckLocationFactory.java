package com.preemptive.dasho;

import com.preemptive.dasho.AdapterFactory;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.ObfuscationStep;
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

