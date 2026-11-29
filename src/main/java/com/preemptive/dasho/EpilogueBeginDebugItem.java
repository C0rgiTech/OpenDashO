package com.preemptive.dasho;

import com.preemptive.dasho.ArrayPayloadInstruction2;
import com.preemptive.dasho.DebugItemReader;
import com.preemptive.dasho.NonNull;

public class EpilogueBeginDebugItem
extends DebugItemReader
implements ArrayPayloadInstruction2 {
    public EpilogueBeginDebugItem(int param1) {
        super(param1);
    }

    @NonNull
    public static EpilogueBeginDebugItem convert(@NonNull ArrayPayloadInstruction2 param0) {
        if (param0 instanceof EpilogueBeginDebugItem) {
            return (EpilogueBeginDebugItem)param0;
        }
        return new EpilogueBeginDebugItem(param0.getCodeAddress());
    }

    @Override
    public int getDebugItemType() {
        return 8;
    }
}

