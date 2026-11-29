package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRegexElement;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.NamedStringListMessage;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.QualifiedName;

public class QualifiedNameExpression
extends AbstractRegexElement {
    @NonNull
    public final DexFileReader constantPool;
    private final int index;

    public QualifiedNameExpression(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, int param3) {
        this.constantPool = param1;
        this.index = param2.readUnsignedShortAt(param3 + 1);
    }

    @Override
    @NonNull
    public QualifiedName getPrototype() {
        return new NamedStringListMessage(this.constantPool, this.index);
    }
}

