package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.attributes.ExceptionTableEntry;

public class InstructionLocation
extends ExceptionTableEntry {
    private BytecodeInstruction startInstruction;
    private BytecodeInstruction endInstruction;
    private BytecodeInstruction originInstruction;

    public InstructionLocation(BytecodeInstruction param1, BytecodeInstruction param2, BytecodeInstruction param3, ClassInfo param4) {
        super(param4);
        this.startInstruction = param1;
        this.endInstruction = param2;
        this.originInstruction = param3;
    }

    @Override
    public void setPosition(int param1, int param2, int param3) {
        super.setPosition(this.startInstruction.offset, this.endInstruction.offset, this.originInstruction.offset);
    }

    public void applyPosition() {
        super.setPosition(this.startInstruction.offset, this.endInstruction.offset, this.originInstruction.offset);
    }

    public BytecodeInstruction getStartInstruction() {
        return this.startInstruction;
    }

    public BytecodeInstruction getEndInstruction() {
        return this.endInstruction;
    }

    public BytecodeInstruction getOriginInstruction() {
        return this.originInstruction;
    }
}
