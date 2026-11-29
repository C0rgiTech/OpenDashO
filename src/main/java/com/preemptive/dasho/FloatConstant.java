package com.preemptive.dasho;

import com.preemptive.dasho.ConstantPoolItem;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class FloatConstant
extends ConstantPoolItem {
    private final float value;

    public float getValue() {
        return this.value;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof FloatConstant)) return false;
        if (Float.compare(((FloatConstant)param1).value, this.value) != 0) return false;
        return true;
    }

    public int hashCode() {
        return (int)(this.value * 119.0f);
    }

    public FloatConstant(DataInput param1) throws IOException {
        this.value = param1.readFloat();
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(4);
        param1.writeFloat(this.getValue());
    }

    @Override
    public byte getTag() {
        return 4;
    }

    @Override
    public String getConstantTypeName2() {
        return "Float";
    }

    @Override
    public String getSuffix() {
        return null;
    }

    @Override
    public String formatValue() {
        return String.format("%gf", Float.valueOf(this.value));
    }
}

