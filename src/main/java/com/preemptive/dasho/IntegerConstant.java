package com.preemptive.dasho;

import com.preemptive.dasho.ConstantPoolItem;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class IntegerConstant
extends ConstantPoolItem {
    private final int value;

    public int getValue() {
        return this.value;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof IntegerConstant)) return false;
        if (((IntegerConstant)param1).value != this.value) return false;
        return true;
    }

    public int hashCode() {
        return this.value * 119;
    }

    public IntegerConstant(DataInput param1) throws IOException {
        this(param1.readInt());
    }

    public IntegerConstant(int param1) {
        this.value = param1;
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(3);
        param1.writeInt(this.getValue());
    }

    @Override
    public byte getTag() {
        return 3;
    }

    @Override
    public String getConstantTypeName2() {
        return "Integer";
    }

    @Override
    public String getSuffix() {
        return null;
    }

    @Override
    public String formatValue() {
        return String.format("%d", this.value);
    }
}

