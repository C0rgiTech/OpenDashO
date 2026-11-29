package com.preemptive.dasho;

import com.preemptive.dasho.ByteArrayReader;
import com.preemptive.dasho.BytecodeInstruction;
import com.preemptive.dasho.SwitchPayloadWriter;
import java.util.ArrayList;
import java.util.List;

public class LookupSwitchReader
extends SwitchPayloadWriter {
    public LookupSwitchReader(int param1, int param2) {
        super(param1, param2);
    }

    @Override
    public void updateJumpOffset() {
        List v1 = (List)this.getPayload();
        this.writeIntAt(0, ((BytecodeInstruction)v1.get((int)0)).offset - this.offset);
        for (int v2 = 1; v2 < v1.size(); ++v2) {
            this.writeIntAt((v2 << 2) + 8, ((BytecodeInstruction)v1.get((int)v2)).offset - this.offset);
        }
    }

    @Override
    public void setSwitchData(ByteArrayReader param1) {
        this.padToAlignment(param1);
        int v2 = this.backpatchOffset(param1) + this.offset;
        int v3 = this.backpatchOffset(param1);
        int v4 = this.backpatchOffset(param1);
        int v5 = v4 - v3 + 1;
        if (v5 < 0) {
            throw new RuntimeException("Bad count in lookupswitch");
        }
        this.labels = new ArrayList(v5 + 1);
        this.labels.add(v2);
        while (true) {
            int n = v5;
            v5 += -1;
            if (n <= 0) {
                return;
            }
            this.labels.add(this.backpatchOffset(param1) + this.offset);
        }
    }
}

