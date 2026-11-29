package com.preemptive.dasho;

import com.preemptive.dasho.BuilderDebugItem;
import com.preemptive.dasho.SwitchElement;

public class PrologueEndDebugItem
extends BuilderDebugItem
implements SwitchElement {
    @Override
    public int getDebugItemType() {
        return 7;
    }
}

