package com.preemptive.dasho;

import com.preemptive.dasho.ConstantPoolItem;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class LongConstant
extends ConstantPoolItem {
    private final long value;

    public long getValue() {
        return this.value;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof LongConstant)) return false;
        if (((LongConstant)param1).value != this.value) return false;
        return true;
    }

    public int hashCode() {
        return (int)(this.value * 17L);
    }

    public LongConstant(DataInput param1) throws IOException {
        this.value = param1.readLong();
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(5);
        param1.writeLong(this.getValue());
    }

    @Override
    public byte getTag() {
        return 5;
    }

    @Override
    public String getConstantTypeName2() {
        return "Long";
    }

    @Override
    public String getSuffix() {
        return null;
    }

    @Override
    public String formatValue() {
        return String.format("%dL", this.value);
    }
}

