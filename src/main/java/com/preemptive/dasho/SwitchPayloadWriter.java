package com.preemptive.dasho;

import com.preemptive.dasho.ByteArrayReader;
import com.preemptive.dasho.BytecodeInstruction;
import com.preemptive.dasho.InstructionBlockList;
import java.util.Iterator;
import java.util.List;

public class SwitchPayloadWriter
extends BytecodeInstruction {
    public List<Integer> labels;

    public SwitchPayloadWriter(int param1, int param2) {
        super(param1, param2);
    }

    public void writeSwitchPayload(List<InstructionBlockList> param1, int param2, int param3) {
        this.setLabelListPayload(param1);
        this.clearOperands();
        int v4 = (param1.size() << 2) + 9;
        while (true) {
            if ((v4 += -1) <= 0) {
                this.writeIntAt(4, param2);
                this.writeIntAt(8, param3);
                return;
            }
            this.addOperandByte(0);
        }
    }

    @Override
    public final void resolveJumpTarget(List<BytecodeInstruction> param1) {
        Iterator<Integer> v2 = this.labels.iterator();
        while (true) {
            if (!v2.hasNext()) {
                this.labels = null;
                return;
            }
            Integer v3 = v2.next();
            this.writeLabelReference(v3, param1);
        }
    }

    public void writeLabelReference(int param1, List<BytecodeInstruction> param2) {
        this.addInstructionPayload(SwitchPayloadWriter.findByOffset((int)param1, param2));
    }

    public void padToAlignment(ByteArrayReader param1) {
        int v2 = param1.getPosition() % 4;
        if (v2 != 0) {
            param1.skip(4 - v2);
        }
    }

    public int backpatchOffset(ByteArrayReader param1) {
        int v2 = param1.readInt();
        param1.skip(-4);
        this.writeInt(param1);
        return v2;
    }

    public void writeInt(ByteArrayReader param1) {
        this.addOperandByte(param1.readUnsignedByte());
        this.addOperandByte(param1.readUnsignedByte());
        this.addOperandByte(param1.readUnsignedByte());
        this.addOperandByte(param1.readUnsignedByte());
    }

    public void writeIntAt(int param1, int param2) {
        this.setOperand(param1++, param2 >> 24 & 0xFF);
        this.setOperand(param1++, param2 >> 16 & 0xFF);
        this.setOperand(param1++, param2 >> 8 & 0xFF);
        this.setOperand(param1, param2 & 0xFF);
    }
}

