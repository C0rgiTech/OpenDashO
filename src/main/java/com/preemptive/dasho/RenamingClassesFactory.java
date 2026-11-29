package com.preemptive.dasho;

import com.preemptive.dasho.AdapterFactory;
import com.preemptive.dasho.ObfuscationStep;
import com.preemptive.dasho.RenamingClassesOption;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.RenamingClassesType;

public class RenamingClassesFactory
implements AdapterFactory<RenamingClassesType, RenamingClassesOption> {
    private ObjectFactory objectFactory;

    public RenamingClassesFactory(ObjectFactory param1) {
        this.objectFactory = param1;
    }

    @Override
    public RenamingClassesOption create(RenamingClassesType param1, ObfuscationStep param2) {
        return new RenamingClassesOption(param1, this.objectFactory);
    }

    public RenamingClassesOption create(ObfuscationStep param1) {
        return new RenamingClassesOption(this.objectFactory.createRenamingClassesType(), this.objectFactory);
    }
}

