package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.StackMapFrame;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;

public final class StackMapTableAttribute
extends ClassFileAttribute {
    private final int frameCount;
    private final ArrayList frames = new ArrayList();

    public StackMapTableAttribute(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        this.frameCount = param3.readUnsignedShort();
        if (this.frameCount <= 0) return;
        StackMapFrame v5 = null;
        int v6 = 0;
        while (v6 < this.frameCount) {
            StackMapFrame v7 = new StackMapFrame(param3, param4, v5);
            this.frames.add(v7);
            v5 = v7;
            ++v6;
        }
        return;
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.frameCount);
        for (int v3 = 0; v3 < this.frameCount; ++v3) {
            ((StackMapFrame)this.frames.get(v3)).write(param1);
        }
    }

    @Override
    public void resolve(ClassRepository param1) throws DashOException {
        super.resolve(param1);
        for (int v2 = 0; v2 < this.frameCount; ++v2) {
            ((StackMapFrame)this.frames.get(v2)).remapTypes(param1);
        }
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (!this.isResolved()) return;
        super.accept(param1, param2);
        int v3 = 0;
        while (v3 < this.frameCount) {
            ((StackMapFrame)this.frames.get(v3)).accept(param1, param2);
            ++v3;
        }
        return;
    }
}

