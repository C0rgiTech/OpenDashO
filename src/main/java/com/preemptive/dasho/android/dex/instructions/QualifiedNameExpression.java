package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.AbstractRegexElement;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.android.dex.NamedStringListMessage;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.QualifiedName;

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
