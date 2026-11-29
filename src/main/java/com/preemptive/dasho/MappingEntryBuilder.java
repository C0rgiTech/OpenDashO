package com.preemptive.dasho;

import com.preemptive.dasho.FluentMemberBuilder;
import com.preemptive.dasho.MethodParameters;
import com.preemptive.dasho.ParsedMethodDescriptor2;

public interface MappingEntryBuilder
extends FluentMemberBuilder<MappingEntryBuilder, ParsedMethodDescriptor2> {
    public MappingEntryBuilder setModifiers(MethodParameters var1);

    public MappingEntryBuilder toConfig();
}

