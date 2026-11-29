package com.preemptive.dasho;

import com.preemptive.dasho.ConstantPoolItem;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class DoubleConstant2
extends ConstantPoolItem {
    private final double value;

    public double getValue() {
        return this.value;
    }

    public DoubleConstant2(DataInput param1) throws IOException {
        this.value = param1.readDouble();
    }

    public int hashCode() {
        return (int)(this.value * 117.0);
    }

    public boolean equals(Object param1) {
        return param1 instanceof DoubleConstant2 && Double.compare(((DoubleConstant2)param1).value, this.value) == 0;
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(6);
        param1.writeDouble(this.getValue());
    }

    @Override
    public byte getTag() {
        return 6;
    }

    @Override
    public String getConstantTypeName2() {
        return "Double";
    }

    @Override
    public String getSuffix() {
        return null;
    }

    @Override
    public String formatValue() {
        return String.format("%gd", this.value);
    }
}

