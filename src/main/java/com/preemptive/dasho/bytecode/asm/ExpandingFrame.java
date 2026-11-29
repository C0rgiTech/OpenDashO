package com.preemptive.dasho.bytecode.asm;

import org.objectweb.asm.Frame;
import org.objectweb.asm.Label;
import org.objectweb.asm.Symbol;
import org.objectweb.asm.SymbolTable;

public final class ExpandingFrame
extends Frame {
    public ExpandingFrame(Label param1) {
        super(param1);
    }

    public final void execute(int param1, int param2, Symbol param3, SymbolTable param4) {
        super.execute(param1, param2, param3, param4);
        Frame v5 = new Frame(null);
        this.merge(param4, v5, 0);
        this.copyFrom(v5);
    }
}
