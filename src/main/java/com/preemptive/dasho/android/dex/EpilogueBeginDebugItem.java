package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;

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
