package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.ThreeRegisterInstruction2;

public class ThreeRegisterInstruction
extends AbstractInstruction
implements ThreeRegisterInstruction2 {
    public static final Format OPCODE = Format.Format23x;
    public final int registerA;
    public final int registerB;
    public final int registerC;

    public ThreeRegisterInstruction(@NonNull Opcode param1, int param2, int param3, int param4) {
        super(param1);
        this.registerA = Preconditions2.checkRegisterByte(param2);
        this.registerB = Preconditions2.checkRegisterByte(param3);
        this.registerC = Preconditions2.checkRegisterByte(param4);
    }

    @Override
    public int getRegisterA() {
        return this.registerA;
    }

    @Override
    public int getRegisterB() {
        return this.registerB;
    }

    @Override
    public int getRegisterC() {
        return this.registerC;
    }

    public Format getFormat() {
        return OPCODE;
    }
    public Opcode getOpcode() {
        return this.owner;
    }
}
