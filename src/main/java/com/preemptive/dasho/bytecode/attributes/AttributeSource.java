package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.project.rules.NamedFeature;
import com.preemptive.dasho.project.rules.SupertypeAware;

public interface AttributeSource
extends NamedFeature {
    public SupertypeAware getClassDefinition();
}
