package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.PoolItemProvider;

public class ClassReference
implements PoolItemProvider {
    private ClassConstant2 rawReference;
    private ClassInfo resolvedClass;

    public ClassReference(ClassConstant2 param1) {
        this.rawReference = param1;
    }

    public ClassInfo getResolvedClass() {
        return this.resolvedClass;
    }

    public ClassConstant2 getReference() {
        if (this.resolvedClass != null) {
            return this.resolvedClass.getConstantPool();
        }
        return this.rawReference;
    }

    public ClassName getOwnerClass() {
        if (this.resolvedClass != null) {
            return this.resolvedClass.getClassRef();
        }
        return this.rawReference.toClassRef();
    }

    public ClassName getTargetClass() {
        if (this.resolvedClass != null) {
            return this.resolvedClass.getResolvedRef();
        }
        return this.rawReference.toClassRef();
    }

    @Override
    public ConstantPoolItem getCodeRange() {
        return this.getReference();
    }

    public void setResolvedClass(ClassInfo param1) {
        this.resolvedClass = param1;
    }
}

