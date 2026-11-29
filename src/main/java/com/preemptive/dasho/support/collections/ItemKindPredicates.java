package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.android.dex.Opcode;

public final class ItemKindPredicates {
    public static boolean isFrameItem(Opcode param0) {
        if (param0 == Opcode.INVOKE_STATIC) return true;
        if (param0 != Opcode.INVOKE_STATIC_RANGE) return false;
        return true;
    }

    public static boolean isLineNumberItem(Opcode param0) {
        if (param0 == Opcode.INVOKE_POLYMORPHIC) return true;
        if (param0 != Opcode.INVOKE_POLYMORPHIC_RANGE) return false;
        return true;
    }
}
