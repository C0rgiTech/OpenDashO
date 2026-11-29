package com.preemptive.dasho.android.dex;

import javax.annotation.Nullable;

public interface NamedNode
extends DebugItem2 {
    @Nullable
    public String getSourceFile();

    @Nullable
    public TypeName getSourceFileReference();
}
