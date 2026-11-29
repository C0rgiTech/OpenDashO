package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassReference;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class ClassConstant
extends ClassFileAttribute {
    private ClassReference nameRef;
    private boolean resolvable = true;

    public ClassConstant(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        this.nameRef = new ClassReference((ClassConstant2)param4.getEntry(v5));
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.nameRef.getReference().getIndex());
    }

    @Override
    public boolean isResolved() {
        if (!super.isResolved()) return false;
        if (!this.resolvable) return false;
        return true;
    }

    @Override
    public void resolve(ClassRepository param1) {
        ClassName v2 = this.nameRef.getOwnerClass();
        if (this.nameRef.getResolvedClass() != null || !param1.containsClassForType(v2)) {
            return;
        }
        this.nameRef.setResolvedClass(param1.findClassByType(v2));
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (!this.isResolved()) return;
        if (this.nameRef.getResolvedClass() == null && param1.containsClassForType(this.nameRef.getOwnerClass())) {
            ClassInfo v3 = param1.findClassByType(this.nameRef.getOwnerClass());
            if (v3 == null) {
                this.resolvable = false;
                return;
            }
            this.nameRef.setResolvedClass(v3);
        }
        super.accept(param1, param2);
        this.nameRef.getReference().accept(param1, param2);
    }

    public ClassInfo getClassModel() {
        return this.nameRef.getResolvedClass();
    }
}

