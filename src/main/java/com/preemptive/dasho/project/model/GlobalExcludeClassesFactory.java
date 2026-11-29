package com.preemptive.dasho.project.model;

import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.dox.model.GlobalExcludeClassesType;
import com.preemptive.dasho.dox.model.ObjectFactory;

public class GlobalExcludeClassesFactory
implements AdapterFactory<GlobalExcludeClassesType, ExcludeClass> {
    private ObjectFactory objectFactory;

    public GlobalExcludeClassesFactory(ObjectFactory param1) {
        this.objectFactory = param1;
    }

    @Override
    public ExcludeClass create(GlobalExcludeClassesType param1, ObfuscationStep param2) {
        return new ExcludeClass(param1, this.objectFactory);
    }

    public ExcludeClass create(ObfuscationStep param1) {
        return new ExcludeClass(this.objectFactory.createGlobalExcludeClassesType(), this.objectFactory);
    }
}
