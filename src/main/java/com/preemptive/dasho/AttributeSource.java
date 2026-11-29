package com.preemptive.dasho;

import com.preemptive.dasho.NamedFeature;
import com.preemptive.dasho.SupertypeAware;

public interface AttributeSource
extends NamedFeature {
    public SupertypeAware getClassDefinition();
}

