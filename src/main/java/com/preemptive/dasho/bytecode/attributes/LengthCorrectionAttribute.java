package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.support.io.ByteArrayReader;
import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;

public final class LengthCorrectionAttribute
extends BytecodeInstruction {
    public LengthCorrectionAttribute(int param1, int param2) {
        super(param1, param2);
    }

    @Override
    public void updateJumpOffset() {
        BytecodeInstruction v1 = (BytecodeInstruction)this.getPayload();
        int v2 = v1.offset - this.offset;
        this.setOperand(0, v2 >> 24 & 0xFF);
        this.setOperand(1, v2 >> 16 & 0xFF);
        this.setOperand(2, v2 >> 8 & 0xFF);
        this.setOperand(3, v2 & 0xFF);
    }

    @Override
    public void setSwitchData(ByteArrayReader param1) {
        int v2 = param1.readUnsignedByte() == 132 ? 5 : 3;
        param1.skip(-1);
        while (true) {
            int n = v2;
            v2 += -1;
            if (n <= 0) {
                return;
            }
            this.addOperandByte(param1.readUnsignedByte());
        }
    }
}
