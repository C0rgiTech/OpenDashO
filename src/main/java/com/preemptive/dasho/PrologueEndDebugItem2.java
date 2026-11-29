package com.preemptive.dasho;

import com.preemptive.dasho.DebugItemReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.SwitchElement;

public class PrologueEndDebugItem2
extends DebugItemReader
implements SwitchElement {
    public PrologueEndDebugItem2(int param1) {
        super(param1);
    }

    @NonNull
    public static PrologueEndDebugItem2 convert(@NonNull SwitchElement param0) {
        if (param0 instanceof PrologueEndDebugItem2) {
            return (PrologueEndDebugItem2)param0;
        }
        return new PrologueEndDebugItem2(param0.getCodeAddress());
    }

    @Override
    public int getDebugItemType() {
        return 7;
    }
}

