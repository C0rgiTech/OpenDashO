package com.preemptive.dasho.bytecode.asm;

import org.objectweb.asm.ByteVector;
import org.objectweb.asm.Label;

public final class TryCatchBlock {
    public final Label start;
    public final Label end;
    public final Label handler;
    public final int typeIndex;
    public final String typeDescriptor;
    public TryCatchBlock next;

    public TryCatchBlock(Label param1, Label param2, Label param3, int param4, String param5) {
        this.start = param1;
        this.end = param2;
        this.handler = param3;
        this.typeIndex = param4;
        this.typeDescriptor = param5;
    }

    public TryCatchBlock(TryCatchBlock param1, Label param2, Label param3) {
        this(param2, param3, param1.handler, param1.typeIndex, param1.typeDescriptor);
        this.next = param1.next;
    }

    public static TryCatchBlock moveLabels(TryCatchBlock param0, Label param1, Label param2) {
        if (param0 == null) {
            return null;
        }
        param0.next = TryCatchBlock.moveLabels(param0.next, param1, param2);
        int v3 = param0.start.bytecodeOffset;
        int v4 = param0.end.bytecodeOffset;
        int v5 = param1.bytecodeOffset;
        int v6 = param2 == null ? Integer.MAX_VALUE : param2.bytecodeOffset;
        if (v5 >= v4) return param0;
        if (v6 <= v3) {
            return param0;
        }
        if (v5 <= v3) {
            if (v6 < v4) return new TryCatchBlock(param0, param2, param0.end);
            return param0.next;
        }
        if (v6 < v4) {
            param0.next = new TryCatchBlock(param0, param2, param0.end);
            return new TryCatchBlock(param0, param0.start, param1);
        }
        return new TryCatchBlock(param0, param0.start, param1);
    }

    public static int compareStart(TryCatchBlock param0) {
        int v1 = 0;
        TryCatchBlock v2 = param0;
        while (v2 != null) {
            ++v1;
            v2 = v2.next;
        }
        return v1;
    }

    public static int compareEnd(TryCatchBlock param0) {
        return 2 + 8 * TryCatchBlock.compareStart(param0);
    }

    public static void writeTo(TryCatchBlock param0, ByteVector param1) {
        param1.putShort(TryCatchBlock.compareStart(param0));
        TryCatchBlock v2 = param0;
        while (v2 != null) {
            param1.putShort(v2.start.bytecodeOffset).putShort(v2.end.bytecodeOffset).putShort(v2.handler.bytecodeOffset).putShort(v2.typeIndex);
            v2 = v2.next;
        }
    }
}
