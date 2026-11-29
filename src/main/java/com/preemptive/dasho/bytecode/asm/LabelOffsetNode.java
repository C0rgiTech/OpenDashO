package com.preemptive.dasho.bytecode.asm;

import org.objectweb.asm.Label;

public final class LabelOffsetNode {
    public final int offset;
    public final Label label;
    public LabelOffsetNode next;

    public LabelOffsetNode(int param1, Label param2, LabelOffsetNode param3) {
        this.offset = param1;
        this.label = param2;
        this.next = param3;
    }
}
