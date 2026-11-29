package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.project.model.FluentMemberBuilder;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.bytecode.model.ParsedMethodDescriptor2;

public interface MappingEntryBuilder
extends FluentMemberBuilder<MappingEntryBuilder, ParsedMethodDescriptor2> {
    public MappingEntryBuilder setModifiers(MethodParameters var1);

    public MappingEntryBuilder toConfig();
}
