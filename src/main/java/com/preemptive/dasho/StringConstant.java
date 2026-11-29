package com.preemptive.dasho;

import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class StringConstant
extends ConstantPoolItem {
    private Utf8Constant2 utf8;
    private int utf8Index;

    public void setUtf8(Utf8Constant2 param1) {
        this.utf8 = param1;
    }

    public Utf8Constant2 getUtf8() {
        return this.utf8;
    }

    public String getStringValue() {
        return this.utf8.getValue();
    }

    public StringConstant(ConstantPoolItem param1) {
        this.utf8 = (Utf8Constant2)param1;
    }

    public StringConstant(DataInput param1) throws IOException {
        this.utf8Index = param1.readUnsignedShort();
    }

    public int hashCode() {
        return this.utf8.hashCode();
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof StringConstant)) {
            return false;
        }
        StringConstant v2 = (StringConstant)param1;
        return this.utf8.equals(v2.getUtf8());
    }

    @Override
    public void resolve(ConstantPool param1) {
        this.utf8 = (Utf8Constant2)param1.getEntry(this.utf8Index);
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(8);
        // NOTE(deobf): route child slots through the pool currently being written
        param1.writeShort(ConstantPool.slotOf(this.getUtf8()));
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        this.utf8.accept(param1, param2);
    }

    @Override
    public byte getTag() {
        return 8;
    }

    @Override
    public String getConstantTypeName2() {
        return "String";
    }

    @Override
    public String getSuffix() {
        return String.format("#%d", this.utf8.getIndex());
    }

    @Override
    public String formatValue() {
        return this.utf8.getValue();
    }
}

