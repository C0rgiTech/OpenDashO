package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.attributes.AttributeSource;

public interface NamedCheckable
extends AttributeSource {
    public String getMethodDescriptor();
}
