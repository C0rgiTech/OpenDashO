package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.model.ClassName;

import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.model.ClassReference;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOError;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ExceptionsAttribute
extends ClassFileAttribute {
    private final List<ClassReference> exceptionClasses;

    public ExceptionsAttribute(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        ConstantPoolItem v7;
        int v5 = param3.readUnsignedShort();
        this.exceptionClasses = new ArrayList<ClassReference>(v5);
        int v6 = 0;
        while (v6 < v5) {
            v7 = param4.getEntry(param3.readUnsignedShort());
            if (!(v7 instanceof ClassConstant2)) {
                throw new DashOError("Malformed class file: non-class constant referenced by exception attribute.");
            }
            this.exceptionClasses.add(new ClassReference((ClassConstant2)v7));
            ++v6;
        }
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.exceptionClasses.size());
        for (ClassReference v4 : this.exceptionClasses) {
            param1.writeShort(v4.getReference().getIndex());
        }
    }

    @Override
   public void resolve(ClassRepository param1) {
      for (ClassReference v3 : this.exceptionClasses) {
         ClassName v4 = v3.getOwnerClass();
         if (param1.containsClassForType(v4)) {
            try {
               v3.setResolvedClass(param1.loadClassByType(v4));
            } catch (Exception var5) {
            }
         }
      }
   }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (!this.isResolved()) return;
        super.accept(param1, param2);
        Iterator<ClassReference> v3 = this.exceptionClasses.iterator();
        while (v3.hasNext()) {
            ClassReference v4 = v3.next();
            v4.getReference().accept(param1, param2);
        }
        return;
    }
}
