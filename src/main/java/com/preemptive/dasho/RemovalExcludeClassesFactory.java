package com.preemptive.dasho;

import com.preemptive.dasho.AdapterFactory;
import com.preemptive.dasho.ObfuscationStep;
import com.preemptive.dasho.RemovalExcludeClassesOption;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.RemovalExcludeClassesType;

public class RemovalExcludeClassesFactory
implements AdapterFactory<RemovalExcludeClassesType, RemovalExcludeClassesOption> {
    private ObjectFactory objectFactory;

    public RemovalExcludeClassesFactory(ObjectFactory param1) {
        this.objectFactory = param1;
    }

    @Override
    public RemovalExcludeClassesOption create(RemovalExcludeClassesType param1, ObfuscationStep param2) {
        return new RemovalExcludeClassesOption(param1, this.objectFactory);
    }

    public RemovalExcludeClassesOption create(ObfuscationStep param1) {
        return new RemovalExcludeClassesOption(this.objectFactory.createRemovalExcludeClassesType(), this.objectFactory);
    }
}

