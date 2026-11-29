package com.preemptive.dasho;

import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.TypeName;
import javax.annotation.Nullable;

public interface NamedNode
extends DebugItem2 {
    @Nullable
    public String getSourceFile();

    @Nullable
    public TypeName getSourceFileReference();
}

