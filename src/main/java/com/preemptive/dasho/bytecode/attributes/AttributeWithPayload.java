package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.model.ClassPoolAware;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolTagReader;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class AttributeWithPayload
extends ClassFileAttribute
implements ClassPoolAware {
    private final ConstantPoolTagReader payload;

    public AttributeWithPayload(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        this.payload = new ConstantPoolTagReader(param3, param4);
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        this.payload.writeTag(param1, param2);
    }

    @Override
    public void resolve(ClassRepository param1) throws DashOException {
        this.payload.readTypeAnnotationTarget(param1);
    }

    @Override
    public void collectClasses(ClassRepository param1) throws DashOException {
        this.payload.readTypeAnnotation(param1);
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            this.payload.readAnnotation(param1, param2);
            super.accept(param1, param2);
        }
    }
}
